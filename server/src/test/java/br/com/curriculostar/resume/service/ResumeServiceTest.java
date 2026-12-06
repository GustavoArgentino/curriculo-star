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
import br.com.curriculostar.resume.dto.CourseData;
import br.com.curriculostar.resume.dto.CourseRequest;
import br.com.curriculostar.resume.dto.CourseResponse;
import br.com.curriculostar.resume.dto.EducationData;
import br.com.curriculostar.resume.dto.EducationRequest;
import br.com.curriculostar.resume.dto.EducationResponse;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceRequest;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.LanguageData;
import br.com.curriculostar.resume.dto.LanguageRequest;
import br.com.curriculostar.resume.dto.LanguageResponse;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.dto.ResumeRequest;
import br.com.curriculostar.resume.model.Course;
import br.com.curriculostar.resume.model.Education;
import br.com.curriculostar.resume.model.EducationLevel;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.ExperienceType;
import br.com.curriculostar.resume.model.Language;
import br.com.curriculostar.resume.model.LanguageLevel;
import br.com.curriculostar.resume.model.Resume;
import br.com.curriculostar.resume.repository.CourseRepository;
import br.com.curriculostar.resume.repository.EducationRepository;
import br.com.curriculostar.resume.repository.ExperienceRepository;
import br.com.curriculostar.resume.repository.LanguageRepository;
import br.com.curriculostar.resume.repository.ResumeRepository;

class ResumeServiceTest {

	private final UUID profile = UUID.randomUUID();
	private final ResumeRepository resumes = mock(ResumeRepository.class);
	private final ExperienceRepository experiences = mock(ExperienceRepository.class);
	private final EducationRepository educations = mock(EducationRepository.class);
	private final LanguageRepository languages = mock(LanguageRepository.class);
	private final CourseRepository courses = mock(CourseRepository.class);
	private final ResumeService service = new ResumeService(resumes, experiences, educations, languages, courses);
	private final Resume resume = new Resume(profile, data());
	private final UUID resumeId = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(resume, "id", resumeId);
		when(resumes.findByIdAndProfileId(resumeId, profile)).thenReturn(Optional.of(resume));
		when(resumes.save(any(Resume.class))).thenAnswer(call -> call.getArgument(0));
		when(experiences.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
		when(educations.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
		when(languages.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
		when(courses.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
	}

	private static ResumeData withoutFormalExperience() {
		return new ResumeData("Primeiro emprego", "Ana Souza", null, "ana@email.com", null, null, null, List.of(), true);
	}

	private static ResumeData data() {
		return new ResumeData("Estágio em TI", "Ana Souza", null, "ana@email.com", null, null, null, List.of(), false);
	}

	private static ExperienceData experience(String organization) {
		return new ExperienceData(ExperienceType.JOB, organization, "Atendente", LocalDate.of(2024, 1, 1), null,
				null);
	}

	private static EducationData education(String course) {
		return new EducationData("ETEC", course, EducationLevel.TECHNICAL, null, null);
	}

	private Education savedEducation(String course, int position) {
		Education education = new Education(resumeId, education(course), position);
		ReflectionTestUtils.setField(education, "id", UUID.randomUUID());
		return education;
	}

	private Course savedCourse(String name, int position) {
		Course course = new Course(resumeId, new CourseData(name, null, null, null), position);
		ReflectionTestUtils.setField(course, "id", UUID.randomUUID());
		return course;
	}

	private Language savedLanguage(String name, int position) {
		Language language = new Language(resumeId, new LanguageData(name, LanguageLevel.BASIC), position);
		ReflectionTestUtils.setField(language, "id", UUID.randomUUID());
		return language;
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
				new ExperienceRequest(store.getId(), experience("Loja Nova"))), List.of(), List.of(), List.of()));

		assertThat(detail.experiences()).extracting(item -> item.data().organization())
				.containsExactly("Padaria", "Loja Nova");
		assertThat(detail.experiences().get(1).id()).isEqualTo(store.getId());
		verify(experiences).deleteAll(List.of(market));
	}

	@Test
	void experienceFromAnotherResumeIsNotFound() {
		when(experiences.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of());

		assertThatThrownBy(() -> service.update(profile, resumeId, new ResumeRequest(data(),
				List.of(new ExperienceRequest(UUID.randomUUID(), experience("Loja"))), List.of(), List.of(), List.of())))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(experiences, never()).saveAll(anyList());
	}

	@Test
	void resumeOfAnotherProfileIsNotFound() {
		assertThatThrownBy(() -> service.update(UUID.randomUUID(), resumeId, new ResumeRequest(data(), List.of(), List.of(), List.of(), List.of())))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void updateReconcilesTheEducationsLikeTheExperiences() {
		Education etec = savedEducation("Informática", 0);
		Education senac = savedEducation("Administração", 1);
		when(educations.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(etec, senac));

		ResumeDetail detail = service.update(profile, resumeId, new ResumeRequest(data(), List.of(), List.of(
				new EducationRequest(null, education("Análise de Sistemas")),
				new EducationRequest(etec.getId(), education("Desenvolvimento de Sistemas"))), List.of(), List.of()));

		assertThat(detail.educations()).extracting(item -> item.data().course())
				.containsExactly("Análise de Sistemas", "Desenvolvimento de Sistemas");
		assertThat(detail.educations().get(1).id()).isEqualTo(etec.getId());
		verify(educations).deleteAll(List.of(senac));
	}

	@Test
	void educationFromAnotherResumeIsNotFound() {
		when(educations.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of());

		assertThatThrownBy(() -> service.update(profile, resumeId, new ResumeRequest(data(), List.of(),
				List.of(new EducationRequest(UUID.randomUUID(), education("Informática"))), List.of(), List.of())))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(educations, never()).saveAll(anyList());
	}

	@Test
	void languageFromAnotherResumeIsNotFound() {
		when(languages.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of());

		assertThatThrownBy(() -> service.update(profile, resumeId, new ResumeRequest(data(), List.of(), List.of(),
				List.of(new LanguageRequest(UUID.randomUUID(), new LanguageData("Inglês", LanguageLevel.BASIC))), List.of())))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(languages, never()).saveAll(anyList());
	}

	@Test
	void duplicateCopiesAllTheLists() {
		when(experiences.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(saved("Loja", 0)));
		when(languages.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(savedLanguage("Inglês", 0)));
		when(courses.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(savedCourse("Excel", 0)));
		when(educations.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(savedEducation("Informática", 0)));

		ResumeDetail copy = service.duplicate(profile, resumeId);

		assertThat(copy.experiences()).extracting(ExperienceResponse::data).extracting(ExperienceData::organization)
				.containsExactly("Loja");
		assertThat(copy.educations()).extracting(EducationResponse::data).extracting(EducationData::course)
				.containsExactly("Informática");
		assertThat(copy.languages()).extracting(LanguageResponse::data).extracting(LanguageData::name)
				.containsExactly("Inglês");
		assertThat(copy.courses()).extracting(CourseResponse::data).extracting(CourseData::name)
				.containsExactly("Excel");
	}

	@Test
	void updateReconcilesTheLanguagesLikeTheExperiences() {
		Language english = savedLanguage("Inglês", 0);
		Language french = savedLanguage("Francês", 1);
		when(languages.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(english, french));

		ResumeDetail detail = service.update(profile, resumeId, new ResumeRequest(data(), List.of(), List.of(),
				List.of(new LanguageRequest(null, new LanguageData("Espanhol", LanguageLevel.BASIC)),
						new LanguageRequest(english.getId(), new LanguageData("Inglês", LanguageLevel.ADVANCED))), List.of()));

		assertThat(detail.languages()).extracting(LanguageResponse::data).containsExactly(
				new LanguageData("Espanhol", LanguageLevel.BASIC), new LanguageData("Inglês", LanguageLevel.ADVANCED));
		assertThat(detail.languages().get(1).id()).isEqualTo(english.getId());
		verify(languages).deleteAll(List.of(french));
	}

	@Test
	void updateReconcilesTheCoursesLikeTheExperiences() {
		Course excel = savedCourse("Excel", 0);
		Course word = savedCourse("Word", 1);
		when(courses.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of(excel, word));

		ResumeDetail detail = service.update(profile, resumeId, new ResumeRequest(data(), List.of(), List.of(), List.of(),
				List.of(new CourseRequest(null, new CourseData("Primeiros socorros", "Cruz Vermelha", 2025, 8)),
						new CourseRequest(excel.getId(), new CourseData("Excel avançado", " ", 2024, 20)))));

		assertThat(detail.courses()).extracting(CourseResponse::data).containsExactly(
				new CourseData("Primeiros socorros", "Cruz Vermelha", 2025, 8),
				new CourseData("Excel avançado", null, 2024, 20));
		assertThat(detail.courses().get(1).id()).isEqualTo(excel.getId());
		verify(courses).deleteAll(List.of(word));
	}

	@Test
	void courseFromAnotherResumeIsNotFound() {
		when(courses.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of());

		assertThatThrownBy(() -> service.update(profile, resumeId, new ResumeRequest(data(), List.of(), List.of(), List.of(),
				List.of(new CourseRequest(UUID.randomUUID(), new CourseData("Excel", null, null, null))))))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(courses, never()).saveAll(anyList());
	}

	@Test
	void theNoFormalExperienceMarkIsSavedWhenThereAreNoExperiences() {
		ResumeDetail detail = service.create(profile,
				new ResumeRequest(withoutFormalExperience(), List.of(), List.of(), List.of(), List.of()));

		assertThat(detail.data().noFormalExperience()).isTrue();
	}

	@Test
	void theNoFormalExperienceMarkIsSavedAsFalseWhenThereAreExperiences() {
		when(experiences.findByResumeIdOrderByPosition(resumeId)).thenReturn(List.of());

		ResumeDetail detail = service.update(profile, resumeId, new ResumeRequest(withoutFormalExperience(),
				List.of(new ExperienceRequest(null, experience("Loja"))), List.of(), List.of(), List.of()));

		assertThat(detail.data().noFormalExperience()).isFalse();
	}

	@Test
	void duplicateCopiesTheNoFormalExperienceMark() {
		resume.update(withoutFormalExperience());

		ResumeDetail copy = service.duplicate(profile, resumeId);

		assertThat(copy.data().noFormalExperience()).isTrue();
	}
}
