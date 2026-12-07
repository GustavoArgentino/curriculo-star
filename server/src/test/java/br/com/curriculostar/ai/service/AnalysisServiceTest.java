package br.com.curriculostar.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.ai.dto.AnalysisResponse;
import br.com.curriculostar.ai.model.Analysis;
import br.com.curriculostar.ai.model.AnalysisType;
import br.com.curriculostar.ai.repository.AnalysisRepository;
import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.jobs.service.JobService;
import br.com.curriculostar.resume.service.ExperienceService;
import br.com.curriculostar.resume.service.ResumeService;

class AnalysisServiceTest {

	private final UUID profile = UUID.randomUUID();
	private final UUID resume = UUID.randomUUID();
	private final UUID experience = UUID.randomUUID();

	private final AnalysisRepository analyses = mock(AnalysisRepository.class);
	private final ExperienceService experiences = mock(ExperienceService.class);
	private final AnalysisService service = new AnalysisService(analyses, mock(ResumeService.class), experiences,
			mock(StarImprovementAi.class), mock(AtsAnalysisAi.class), mock(CompatibilityAi.class), mock(JobService.class),
			JsonMapper.builder().build(), mock(TaskExecutor.class),
			new TransactionTemplate(mock(PlatformTransactionManager.class)));

	@Test
	void repeatedRequestReturnsTheTaskAlreadyInProgress() {
		Analysis running = Analysis.starImprovement(profile, resume, experience);
		UUID runningId = UUID.randomUUID();
		ReflectionTestUtils.setField(running, "id", runningId);
		when(analyses.findFirstByTypeAndExperienceIdAndStatusIn(eq(AnalysisType.STAR_IMPROVEMENT), eq(experience),
				anyCollection())).thenReturn(Optional.of(running));

		AnalysisResponse response = service.requestStarImprovement(profile, resume, experience);

		assertThat(response.id()).isEqualTo(runningId);
		verify(analyses, never()).saveAndFlush(any());
	}

	@Test
	void experienceOfAnotherProfileIsNotFound() {
		when(experiences.search(profile, resume, experience)).thenThrow(new ResourceNotFoundException());

		assertThatThrownBy(() -> service.requestStarImprovement(profile, resume, experience))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(analyses, never()).saveAndFlush(any());
	}

	@Test
	void analysisOfAnotherProfileIsNotFound() {
		UUID id = UUID.randomUUID();
		when(analyses.findByIdAndProfileId(id, profile)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.search(profile, id)).isInstanceOf(ResourceNotFoundException.class);
	}
}
