package br.com.curriculostar.pdf.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.curriculostar.pdf.dto.DocumentCourse;
import br.com.curriculostar.pdf.dto.DocumentEducation;
import br.com.curriculostar.pdf.dto.DocumentExperience;
import br.com.curriculostar.pdf.dto.Gap;
import br.com.curriculostar.pdf.dto.ResumeDocument;
import br.com.curriculostar.resume.dto.CourseData;
import br.com.curriculostar.resume.dto.CourseResponse;
import br.com.curriculostar.resume.dto.EducationData;
import br.com.curriculostar.resume.dto.EducationResponse;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.LanguageData;
import br.com.curriculostar.resume.dto.LanguageResponse;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.model.EducationLevel;
import br.com.curriculostar.resume.model.ExperienceType;
import br.com.curriculostar.resume.model.LanguageLevel;

class DocumentBuilderTest {

	private final DocumentBuilder builder = new DocumentBuilder();

	private static ResumeData resume(String objective, List<String> skills) {
		return new ResumeData("Estágio em TI", "Ana Souza", "Hortolândia", "ana@exemplo.com", "19 99999-0000",
				"linkedin.com/in/ana", objective, skills, false);
	}

	private static ResumeDetail detail(ResumeData resume, List<ExperienceResponse> experiences,
			List<EducationResponse> educations) {
		return detail(resume, experiences, educations, List.of());
	}

	private static ResumeDetail detail(ResumeData resume, List<ExperienceResponse> experiences,
			List<EducationResponse> educations, List<LanguageResponse> languages) {
		return detail(resume, experiences, educations, languages, List.of());
	}

	private static ResumeDetail detail(ResumeData resume, List<ExperienceResponse> experiences,
			List<EducationResponse> educations, List<LanguageResponse> languages, List<CourseResponse> courses) {
		return new ResumeDetail(UUID.randomUUID(), resume, experiences, educations, languages, courses, Instant.now());
	}

	private static EducationResponse education(String course, String institution, LocalDate start, LocalDate end) {
		return new EducationResponse(UUID.randomUUID(), new EducationData(institution, course,
				EducationLevel.TECHNICAL, start, end));
	}

	private static ExperienceResponse experience(String role, String organization, LocalDate start, LocalDate end,
			String description) {
		return new ExperienceResponse(UUID.randomUUID(), new ExperienceData(ExperienceType.VOLUNTEERING,
				organization, role, start, end, description));
	}

	@Test
	void buildsTheSectionsInMarketOrderAndOmitsEmptyOnes() {
		ResumeDocument document = builder.build(detail(resume(null, List.of()), List.of(),
				List.of(education("Informática", "ETEC", null, null))));

		assertThat(document.name()).isEqualTo("Ana Souza");
		assertThat(document.objective()).isNull();
		assertThat(document.experiences()).isEmpty();
		assertThat(document.educations()).extracting(DocumentEducation::title).containsExactly("Informática — ETEC");
		assertThat(document.skills()).isEmpty();
		assertThat(document.sections()).containsExactly("Formação");
	}

	@Test
	void turnsEachLineOfTheDescriptionIntoAParagraph() {
		ExperienceResponse ong = experience("Voluntária", "ONG Bairro Feliz", LocalDate.of(2025, 3, 1), null,
				"A ONG tinha filas longas na distribuição de cestas.\n\n  Organizei as senhas e uma planilha de cadastro.  \n");

		DocumentExperience item = builder.build(detail(resume("Atuar com tecnologia", List.of("Excel")),
				List.of(ong), List.of())).experiences().getFirst();

		assertThat(item.title()).isEqualTo("Voluntária — ONG Bairro Feliz");
		assertThat(item.subtitle()).isEqualTo("Voluntariado · mar/2025 – atual");
		assertThat(item.paragraphs()).containsExactly("A ONG tinha filas longas na distribuição de cestas.",
				"Organizei as senhas e uma planilha de cadastro.");
	}

	@Test
	void experienceWithoutDescriptionHasOnlyTheHeaderAndAClosedPeriod() {
		ExperienceResponse course = experience(null, "Alura", LocalDate.of(2024, 1, 10), LocalDate.of(2024, 6, 30),
				" ");

		DocumentExperience item = builder.build(detail(resume(null, List.of()), List.of(course), List.of())).experiences()
				.getFirst();

		assertThat(item.title()).isEqualTo("Alura");
		assertThat(item.subtitle()).isEqualTo("Voluntariado · jan/2024 – jun/2024");
		assertThat(item.paragraphs()).isEmpty();
	}

	@Test
	void keepsTheReceivedExperienceOrder() {
		List<ExperienceResponse> experiences = List.of(
				experience(null, "Atual", LocalDate.of(2023, 1, 1), null, null),
				experience(null, "Antiga", LocalDate.of(2020, 1, 1), LocalDate.of(2020, 6, 1), null));

		List<String> titles = builder.build(detail(resume(null, List.of()), experiences, List.of())).experiences().stream()
				.map(DocumentExperience::title).toList();

		assertThat(titles).containsExactly("Atual", "Antiga");
	}

	@Test
	void findsTheGapsAndPointsToTheCardTheyAreIn() {
		ExperienceResponse ong = experience("Voluntária", "ONG Bairro Feliz", LocalDate.of(2025, 3, 1), null,
				"Organizei as senhas. Com isso, [qual foi o efeito?]");
		EducationResponse etec = education("Informática", "[qual escola?]", null, null);
		CourseResponse excel = new CourseResponse(UUID.randomUUID(), new CourseData("Excel [qual nível?]", "[qual escola?]", null, null));
		LanguageResponse english = new LanguageResponse(UUID.randomUUID(), new LanguageData("[qual idioma?]", LanguageLevel.BASIC));

		List<Gap> gaps = builder.gaps(detail(resume("Atuar em [qual área?]", List.of("Excel")),
				List.of(ong), List.of(etec), List.of(english), List.of(excel)));

		assertThat(gaps).containsExactly(
				new Gap("Currículo", null, "Objetivo", "[qual área?]"),
				new Gap("Voluntária — ONG Bairro Feliz", ong.id(), "O que você fazia", "[qual foi o efeito?]"),
				new Gap("Informática — [qual escola?]", etec.id(), "Instituição", "[qual escola?]"),
				new Gap("Excel [qual nível?]", excel.id(), "Nome do curso", "[qual nível?]"),
				new Gap("Excel [qual nível?]", excel.id(), "Instituição", "[qual escola?]"),
				new Gap("[qual idioma?]", english.id(), "Idioma", "[qual idioma?]"));
	}

	@Test
	void resumeWithoutBracketsHasNoGaps() {
		ExperienceResponse ong = experience("Voluntária", "ONG", LocalDate.of(2025, 3, 1), null,
				"Ação com 30% a menos de fila");

		assertThat(builder.gaps(detail(resume("Atuar com dados", List.of("SQL")), List.of(ong),
				List.of(education("Informática", "ETEC", null, null))))).isEmpty();
	}

	@Test
	void showsTheEducationLevelAndPeriodInTheOrderSent() {
		List<DocumentEducation> educations = builder.build(detail(resume(null, List.of()), List.of(), List.of(
				education("Análise e Desenvolvimento de Sistemas", "Fatec", LocalDate.of(2025, 2, 1),
						LocalDate.of(2027, 12, 1)),
				education("Informática", "ETEC", null, LocalDate.of(2024, 12, 1)),
				education("Administração", "Senac", LocalDate.of(2023, 3, 1), null),
				education("Ensino médio", "E.E. Paulo Freire", null, null)))).educations();

		assertThat(educations).containsExactly(
				new DocumentEducation("Análise e Desenvolvimento de Sistemas — Fatec", "Técnico · fev/2025 – dez/2027"),
				new DocumentEducation("Informática — ETEC", "Técnico · conclusão em dez/2024"),
				new DocumentEducation("Administração — Senac", "Técnico · desde mar/2023"),
				new DocumentEducation("Ensino médio — E.E. Paulo Freire", "Técnico"));
	}

	@Test
	void listsTheLanguagesWithTheLevelAfterTheEducation() {
		ResumeDocument document = builder.build(detail(resume(null, List.of("Excel")), List.of(),
				List.of(education("Informática", "ETEC", null, null)), List.of(
						new LanguageResponse(UUID.randomUUID(), new LanguageData(" Inglês ", LanguageLevel.INTERMEDIATE)),
						new LanguageResponse(UUID.randomUUID(), new LanguageData("Espanhol", LanguageLevel.BASIC)))));

		assertThat(document.languages()).containsExactly("Inglês — Intermediário", "Espanhol — Básico");
		assertThat(document.sections()).containsExactly("Formação", "Idiomas", "Habilidades");
	}

	@Test
	void listsTheCoursesWithTheDetailsThatWereFilled() {
		ResumeDocument document = builder.build(detail(resume(null, List.of("Excel")), List.of(),
				List.of(education("Informática", "ETEC", null, null)),
				List.of(new LanguageResponse(UUID.randomUUID(), new LanguageData("Inglês", LanguageLevel.BASIC))),
				List.of(new CourseResponse(UUID.randomUUID(), new CourseData(" Excel básico ", "Fundação Bradesco", 2024, 20)),
						new CourseResponse(UUID.randomUUID(), new CourseData("Primeiros socorros", " ", null, null)))));

		assertThat(document.courses()).containsExactly(
				new DocumentCourse("Excel básico", "Fundação Bradesco · 2024 · 20 h"),
				new DocumentCourse("Primeiros socorros", null));
		assertThat(document.sections()).containsExactly("Formação", "Cursos e certificados", "Idiomas", "Habilidades");
	}

	@Test
	void buildsEverySectionInTheFinalOrder() {
		ResumeDocument document = builder.build(detail(resume("Atuar com atendimento", List.of("Excel")),
				List.of(experience("Voluntária", "ONG", LocalDate.of(2025, 3, 1), null, null)),
				List.of(education("Informática", "ETEC", null, null)),
				List.of(new LanguageResponse(UUID.randomUUID(), new LanguageData("Inglês", LanguageLevel.BASIC))),
				List.of(new CourseResponse(UUID.randomUUID(), new CourseData("Excel básico", null, null, null)))));

		assertThat(document.sections()).containsExactly("Objetivo", "Experiências", "Formação",
				"Cursos e certificados", "Idiomas", "Habilidades");
	}
}
