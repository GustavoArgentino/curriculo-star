package br.com.curriculostar.ai.service;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.task.TaskExecutor;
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
		Analysis analysis = transaction.execute(status -> analyses
				.findFirstByTypeAndExperienceIdAndStatusIn(AnalysisType.STAR_IMPROVEMENT, experienceId,
						AnalysisStatus.IN_PROGRESS)
				.orElseGet(() -> {
					Analysis fresh = analyses.save(Analysis.starImprovement(profileId, resumeId, experienceId));
					scheduleAfterCommit(fresh.getId(), profileId);
					return fresh;
				}));
		return AnalysisResponse.from(analysis);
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
				aiQueue.execute(() -> process(analysisId, profileId));
			}
		});
	}

	public void process(UUID analysisId, UUID profileId) {
		Analysis analysis = transaction.execute(status -> {
			Analysis found = analyses.findById(analysisId).orElse(null);
			if (found != null && found.getStatus() == AnalysisStatus.PENDING) {
				found.start();
			}
			return found;
		});
		if (analysis == null || analysis.getStatus() != AnalysisStatus.PROCESSING) {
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
			error = "A experiência foi excluída durante a análise.";
		} catch (RuntimeException e) {
			log.error("Unexpected error in analysis {}", analysisId, e);
			error = UNEXPECTED_MESSAGE;
		}
		String finalResult = result;
		String finalError = error;
		transaction.executeWithoutResult(status -> analyses.findById(analysisId).ifPresent(current -> {
			if (finalError == null) {
				current.complete(finalResult);
			} else {
				current.fail(finalError);
			}
		}));
	}
}
