package br.com.curriculostar.resume.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceRequest;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.dto.ResumeRequest;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.ExperienceType;
import br.com.curriculostar.resume.model.Resume;
import br.com.curriculostar.resume.repository.ExperienceRepository;
import br.com.curriculostar.resume.repository.ResumeRepository;

class ResumeServiceTest {

	private final UUID profile = UUID.randomUUID();
	private final ResumeRepository resumes = mock(ResumeRepository.class);
	private final ExperienceRepository experiences = mock(ExperienceRepository.class);
	private final ResumeService service = new ResumeService(resumes, experiences);
	private final Resume resume = new Resume(profile, data());
	private final UUID resumeId = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(resume, "id", resumeId);
		when(resumes.findByIdAndProfileId(resumeId, profile)).thenReturn(Optional.of(resume));
		when(resumes.save(any(Resume.class))).thenAnswer(call -> call.getArgument(0));
		when(experiences.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
	}

	private static ResumeData data() {
		return new ResumeData("Estágio em TI", "Ana Souza", null, "ana@email.com", null, null, null, null, List.of());
	}

	private static ExperienceData experience(String organization) {
		return new ExperienceData(ExperienceType.JOB, organization, "Atendente", LocalDate.of(2024, 1, 1), null,
				null, null, null, null);
	}

	private Experience saved(String organization, int position) {
		Experience experience = new Experience(resumeId, experience(organization), position);
		ReflectionTestUtils.setField(experience, "id", UUID.randomUUID());
		return experience;
	}

	@Test
	void updateKeepsTheIdsAndFollowsTheOrderSent() {
		Experience store = saved("Loja", 0);
		Experience market = saved("Mercado", 1);
		when(experiences.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(store, market));

		ResumeDetail detail = service.update(profile, resumeId, new ResumeRequest(data(), List.of(
				new ExperienceRequest(null, experience("Padaria")),
				new ExperienceRequest(store.getId(), experience("Loja Nova")))));

		assertThat(detail.experiences()).extracting(item -> item.data().organization())
				.containsExactly("Padaria", "Loja Nova");
		assertThat(detail.experiences().get(1).id()).isEqualTo(store.getId());
		verify(experiences).deleteAll(List.of(market));
	}

	@Test
	void experienceFromAnotherResumeIsNotFound() {
		when(experiences.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of());

		assertThatThrownBy(() -> service.update(profile, resumeId, new ResumeRequest(data(),
				List.of(new ExperienceRequest(UUID.randomUUID(), experience("Loja"))))))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(experiences, never()).saveAll(anyList());
	}

	@Test
	void resumeOfAnotherProfileIsNotFound() {
		assertThatThrownBy(() -> service.update(UUID.randomUUID(), resumeId, new ResumeRequest(data(), List.of())))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void duplicateCopiesTheExperiences() {
		when(experiences.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(saved("Loja", 0)));

		ResumeDetail copy = service.duplicate(profile, resumeId);

		assertThat(copy.experiences()).extracting(ExperienceResponse::data).extracting(ExperienceData::organization)
				.containsExactly("Loja");
	}
}
