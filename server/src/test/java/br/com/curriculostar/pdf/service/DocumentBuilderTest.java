package br.com.curriculostar.pdf.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.curriculostar.pdf.dto.DocumentExperience;
import br.com.curriculostar.pdf.dto.Gap;
import br.com.curriculostar.pdf.dto.ResumeDocument;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.model.ExperienceType;

class DocumentBuilderTest {

	private final DocumentBuilder builder = new DocumentBuilder();

	private static ResumeData resume(String objective, String education, List<String> skills) {
		return new ResumeData("Estágio em TI", "Ana Souza", "Hortolândia", "ana@exemplo.com", "19 99999-0000",
				"linkedin.com/in/ana", objective, education, skills);
	}

	private static ExperienceResponse experience(String role, String organization, LocalDate start, LocalDate end,
			String description) {
		return new ExperienceResponse(UUID.randomUUID(), new ExperienceData(ExperienceType.VOLUNTEERING,
				organization, role, start, end, description));
	}

	@Test
	void buildsTheSectionsInMarketOrderAndOmitsEmptyOnes() {
		ResumeDocument document = builder.build(resume(null, "Técnico em Informática", List.of()),
				List.of());

		assertThat(document.name()).isEqualTo("Ana Souza");
		assertThat(document.objective()).isNull();
		assertThat(document.experiences()).isEmpty();
		assertThat(document.education()).isEqualTo("Técnico em Informática");
		assertThat(document.skills()).isEmpty();
		assertThat(document.sections()).containsExactly("Formação");
	}

	@Test
	void turnsEachLineOfTheDescriptionIntoAParagraph() {
		ExperienceResponse ong = experience("Voluntária", "ONG Bairro Feliz", LocalDate.of(2025, 3, 1), null,
				"A ONG tinha filas longas na distribuição de cestas.\n\n  Organizei as senhas e uma planilha de cadastro.  \n");

		DocumentExperience item = builder.build(resume("Atuar com tecnologia", null, List.of("Excel")),
				List.of(ong)).experiences().getFirst();

		assertThat(item.title()).isEqualTo("Voluntária — ONG Bairro Feliz");
		assertThat(item.subtitle()).isEqualTo("Voluntariado · mar/2025 – atual");
		assertThat(item.paragraphs()).containsExactly("A ONG tinha filas longas na distribuição de cestas.",
				"Organizei as senhas e uma planilha de cadastro.");
	}

	@Test
	void experienceWithoutDescriptionHasOnlyTheHeaderAndAClosedPeriod() {
		ExperienceResponse course = experience(null, "Alura", LocalDate.of(2024, 1, 10), LocalDate.of(2024, 6, 30),
				" ");

		DocumentExperience item = builder.build(resume(null, null, List.of()), List.of(course)).experiences()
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

		List<String> titles = builder.build(resume(null, null, List.of()), experiences).experiences().stream()
				.map(DocumentExperience::title).toList();

		assertThat(titles).containsExactly("Atual", "Antiga");
	}

	@Test
	void findsTheGapsAndSaysWhereTheyAre() {
		ExperienceResponse ong = experience("Voluntária", "ONG Bairro Feliz", LocalDate.of(2025, 3, 1), null,
				"Organizei as senhas. Com isso, [qual foi o efeito?]");

		List<Gap> gaps = builder.gaps(resume("Atuar em [qual área?]", null, List.of("Excel")),
				List.of(ong));

		assertThat(gaps).containsExactly(
				new Gap("Currículo", null, "Objetivo", "[qual área?]"),
				new Gap("Voluntária — ONG Bairro Feliz", ong.id(), "O que você fazia", "[qual foi o efeito?]"));
	}

	@Test
	void resumeWithoutBracketsHasNoGaps() {
		ExperienceResponse ong = experience("Voluntária", "ONG", LocalDate.of(2025, 3, 1), null,
				"Ação com 30% a menos de fila");

		assertThat(builder.gaps(resume("Atuar com dados", "Técnico", List.of("SQL")), List.of(ong))).isEmpty();
	}
}
