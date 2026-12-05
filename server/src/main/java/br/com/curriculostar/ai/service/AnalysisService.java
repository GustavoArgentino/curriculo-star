package br.com.curriculostar.ai.service;

import java.util.Optional;
import java.util.UUID;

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

import br.com.curriculostar.ai.dto.AnalysisResponse;
import br.com.curriculostar.ai.exception.AiFailureException;
import br.com.curriculostar.ai.model.Analysis;
import br.com.curriculostar.ai.model.AnalysisStatus;
import br.com.curriculostar.ai.model.AnalysisType;
import br.com.curriculostar.ai.repository.AnalysisRepository;
import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.service.ExperienceService;

@Service
public class AnalysisService {

	private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

	public static final String RESTART_MESSAGE = "O servidor reiniciou durante a análise. Tente de novo.";
	public static final String UNEXPECTED_MESSAGE = "Não foi possível concluir a análise. Tente de novo.";
	public static final String EXPERIENCE_DELETED_MESSAGE = "A experiência foi excluída durante a análise.";
	public static final String QUEUE_FULL_MESSAGE = "A fila da IA não aceitou o pedido. Tente de novo.";

	private final AnalysisRepository analyses;
	private final ExperienceService experiences;
	private final StarImprovementAi starImprovement;
	private final TaskExecutor aiQueue;
	private final TransactionTemplate transaction;

	public AnalysisService(AnalysisRepository analyses, ExperienceService experiences, StarImprovementAi starImprovement,
			@Qualifier("aiQueue") TaskExecutor aiQueue, TransactionTemplate transaction) {
		this.analyses = analyses;
		this.experiences = experiences;
		this.starImprovement = starImprovement;
		this.aiQueue = aiQueue;
		this.transaction = transaction;
	}

	public AnalysisResponse requestStarImprovement(UUID profileId, UUID resumeId, UUID experienceId) {
		experiences.search(profileId, resumeId, experienceId);
		try {
			return AnalysisResponse.from(transaction.execute(status -> inProgress(experienceId).orElseGet(() -> {
				Analysis fresh = analyses.saveAndFlush(Analysis.starImprovement(profileId, resumeId, experienceId));
				scheduleAfterCommit(fresh.getId(), profileId);
				return fresh;
			})));
		} catch (DataIntegrityViolationException concurrentRequest) {
			return AnalysisResponse.from(inProgress(experienceId).orElseThrow(() -> concurrentRequest));
		}
	}

	private Optional<Analysis> inProgress(UUID experienceId) {
		return analyses.findFirstByTypeAndExperienceIdAndStatusIn(AnalysisType.STAR_IMPROVEMENT, experienceId,
				AnalysisStatus.IN_PROGRESS);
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
			ExperienceData data = experiences
					.search(profileId, analysis.getResumeId(), analysis.getExperienceId())
					.data();
			result = starImprovement.improve(data);
		} catch (AiFailureException e) {
			log.warn("AI failure in analysis {}: {}", analysisId, e.getMessage(), e.getCause());
			error = e.getMessage();
		} catch (ResourceNotFoundException e) {
			error = EXPERIENCE_DELETED_MESSAGE;
		} catch (RuntimeException e) {
			log.error("Unexpected error in analysis {}", analysisId, e);
			error = UNEXPECTED_MESSAGE;
		}
		finish(analysisId, result, error);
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
