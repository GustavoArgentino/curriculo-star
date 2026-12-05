package br.com.curriculostar.ai.service;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.ai.dto.AnalysisResponse;
import br.com.curriculostar.ai.dto.CompatibilityResult;
import br.com.curriculostar.ai.dto.CompatibilityScore;
import br.com.curriculostar.ai.exception.AiFailureException;
import br.com.curriculostar.ai.model.Analysis;
import br.com.curriculostar.ai.model.AnalysisStatus;
import br.com.curriculostar.ai.model.AnalysisType;
import br.com.curriculostar.ai.repository.AnalysisRepository;
import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.jobs.service.JobService;
import br.com.curriculostar.resume.service.ExperienceService;
import br.com.curriculostar.resume.service.ResumeService;

@Service
public class AnalysisService {

	private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

	public static final String RESTART_MESSAGE = "O servidor reiniciou durante a análise. Tente de novo.";
	public static final String UNEXPECTED_MESSAGE = "Não foi possível concluir a análise. Tente de novo.";
	public static final String EXPERIENCE_DELETED_MESSAGE = "A experiência foi excluída durante a análise.";
	public static final String RESUME_DELETED_MESSAGE = "O currículo foi excluído durante a análise.";
	public static final String QUEUE_FULL_MESSAGE = "A fila da IA não aceitou o pedido. Tente de novo.";

	private final AnalysisRepository analyses;
	private final ResumeService resumes;
	private final ExperienceService experiences;
	private final StarImprovementAi starImprovement;
	private final AtsAnalysisAi atsAnalysis;
	private final CompatibilityAi compatibility;
	private final JobService jobs;
	private final JsonMapper json;
	private final TaskExecutor aiQueue;
	private final TransactionTemplate transaction;

	public AnalysisService(AnalysisRepository analyses, ResumeService resumes, ExperienceService experiences,
			StarImprovementAi starImprovement, AtsAnalysisAi atsAnalysis, CompatibilityAi compatibility, JobService jobs,
			JsonMapper json, @Qualifier("aiQueue") TaskExecutor aiQueue, TransactionTemplate transaction) {
		this.analyses = analyses;
		this.resumes = resumes;
		this.experiences = experiences;
		this.starImprovement = starImprovement;
		this.atsAnalysis = atsAnalysis;
		this.compatibility = compatibility;
		this.jobs = jobs;
		this.json = json;
		this.aiQueue = aiQueue;
		this.transaction = transaction;
	}

	public AnalysisResponse requestStarImprovement(UUID profileId, UUID resumeId, UUID experienceId) {
		experiences.search(profileId, resumeId, experienceId);
		return request(profileId, () -> improvementInProgress(experienceId),
				() -> Analysis.starImprovement(profileId, resumeId, experienceId));
	}

	public AnalysisResponse requestResumeScore(UUID profileId, UUID resumeId) {
		resumes.search(profileId, resumeId);
		return request(profileId, () -> scoreInProgress(resumeId),
				() -> Analysis.resumeScore(profileId, resumeId));
	}

	public Optional<AnalysisResponse> latestResumeScore(UUID profileId, UUID resumeId) {
		resumes.search(profileId, resumeId);
		return analyses.findFirstByProfileIdAndResumeIdAndTypeAndStatusOrderByCompletedAtDesc(profileId,
				resumeId, AnalysisType.RESUME_SCORE, AnalysisStatus.COMPLETED)
				.map(AnalysisResponse::from);
	}

	public AnalysisResponse requestCompatibility(UUID profileId, UUID resumeId, UUID jobId) {
		resumes.search(profileId, resumeId);
		jobs.detail(profileId, jobId);
		return request(profileId, () -> compatibilityInProgress(resumeId, jobId),
				() -> Analysis.compatibility(profileId, resumeId, jobId));
	}

	public Optional<AnalysisResponse> latestCompatibility(UUID profileId, UUID resumeId, UUID jobId) {
		resumes.search(profileId, resumeId);
		return compatibilityInProgress(resumeId, jobId)
				.or(() -> analyses.findFirstByProfileIdAndResumeIdAndJobIdAndTypeAndStatusOrderByCompletedAtDesc(
						profileId, resumeId, jobId, AnalysisType.COMPATIBILITY, AnalysisStatus.COMPLETED))
				.map(AnalysisResponse::from);
	}

	public List<CompatibilityScore> compatibilityScores(UUID profileId, UUID resumeId,
			Collection<UUID> jobIds) {
		resumes.search(profileId, resumeId);
		if (jobIds.isEmpty()) {
			return List.of();
		}
		Map<UUID, CompatibilityScore> latest = new LinkedHashMap<>();
		analyses.findByProfileIdAndResumeIdAndTypeAndStatusAndJobIdInOrderByCompletedAtDesc(profileId,
				resumeId, AnalysisType.COMPATIBILITY, AnalysisStatus.COMPLETED, jobIds)
				.forEach(analysis -> {
					if (!latest.containsKey(analysis.getJobId())) {
						scoreOf(analysis).ifPresent(score -> latest.put(analysis.getJobId(), score));
					}
				});
		return List.copyOf(latest.values());
	}

	private Optional<CompatibilityScore> scoreOf(Analysis analysis) {
		try {
			CompatibilityResult result = json.readValue(analysis.getResult(), CompatibilityResult.class);
			return Optional.of(new CompatibilityScore(analysis.getJobId(), result.score()));
		} catch (JacksonException e) {
			log.warn("Malformed compatibility result {}", analysis.getId());
			return Optional.empty();
		}
	}

	private AnalysisResponse request(UUID profileId, Supplier<Optional<Analysis>> inProgress,
			Supplier<Analysis> fresh) {
		try {
			return AnalysisResponse.from(transaction.execute(status -> inProgress.get().orElseGet(() -> {
				Analysis created = analyses.saveAndFlush(fresh.get());
				scheduleAfterCommit(created.getId(), profileId);
				return created;
			})));
		} catch (DataIntegrityViolationException concurrentRequest) {
			return AnalysisResponse.from(inProgress.get().orElseThrow(() -> concurrentRequest));
		}
	}

	private Optional<Analysis> improvementInProgress(UUID experienceId) {
		return analyses.findFirstByTypeAndExperienceIdAndStatusIn(AnalysisType.STAR_IMPROVEMENT, experienceId,
				AnalysisStatus.IN_PROGRESS);
	}

	private Optional<Analysis> scoreInProgress(UUID resumeId) {
		return analyses.findFirstByTypeAndResumeIdAndStatusIn(AnalysisType.RESUME_SCORE, resumeId,
				AnalysisStatus.IN_PROGRESS);
	}

	private Optional<Analysis> compatibilityInProgress(UUID resumeId, UUID jobId) {
		return analyses.findFirstByTypeAndResumeIdAndJobIdAndStatusIn(AnalysisType.COMPATIBILITY, resumeId,
				jobId, AnalysisStatus.IN_PROGRESS);
	}

	public AnalysisResponse search(UUID profileId, UUID id) {
		return analyses.findByIdAndProfileId(id, profileId)
				.map(AnalysisResponse::from)
				.orElseThrow(ResourceNotFoundException::new);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void markInterruptedOnStartup() {
		Integer interrupted = transaction.execute(status -> analyses.markInterruptedAsError(RESTART_MESSAGE));
		if (interrupted != null && interrupted > 0) {
			log.info("{} interrupted analysis(es) marked as failed", interrupted);
		}
	}

	private void scheduleAfterCommit(UUID analysisId, UUID profileId) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				try {
					aiQueue.execute(() -> process(analysisId, profileId));
				} catch (TaskRejectedException e) {
					log.error("The AI queue rejected analysis {}", analysisId, e);
					finish(analysisId, null, QUEUE_FULL_MESSAGE);
				}
			}
		});
	}

	public void process(UUID analysisId, UUID profileId) {
		Analysis analysis = transaction.execute(status -> analyses.findById(analysisId)
				.filter(Analysis::start)
				.orElse(null));
		if (analysis == null) {
			return;
		}
		String result = null;
		String error = null;
		try {
			result = run(analysis, profileId);
		} catch (AiFailureException e) {
			log.warn("AI failure in analysis {}: {}", analysisId, e.getMessage(), e.getCause());
			error = e.getMessage();
		} catch (ResourceNotFoundException e) {
			error = analysis.getType() == AnalysisType.STAR_IMPROVEMENT ? EXPERIENCE_DELETED_MESSAGE
					: RESUME_DELETED_MESSAGE;
		} catch (RuntimeException e) {
			log.error("Unexpected error in analysis {}", analysisId, e);
			error = UNEXPECTED_MESSAGE;
		}
		finish(analysisId, result, error);
	}

	private String run(Analysis analysis, UUID profileId) {
		return switch (analysis.getType()) {
			case STAR_IMPROVEMENT -> starImprovement.improve(experiences
					.search(profileId, analysis.getResumeId(), analysis.getExperienceId())
					.data());
			case RESUME_SCORE -> atsAnalysis.analyze(
					resumes.search(profileId, analysis.getResumeId()).data(),
					experiences.list(profileId, analysis.getResumeId()));
			case COMPATIBILITY -> compatibility.compare(
					resumes.search(profileId, analysis.getResumeId()).data(),
					experiences.list(profileId, analysis.getResumeId()),
					jobs.detail(profileId, analysis.getJobId()));
		};
	}

	private void finish(UUID analysisId, String result, String error) {
		transaction.executeWithoutResult(status -> analyses.findById(analysisId).ifPresent(current -> {
			if (error == null && current.processing()) {
				current.complete(result);
			} else if (error != null && !current.finished()) {
				current.fail(error);
			}
		}));
	}
}
