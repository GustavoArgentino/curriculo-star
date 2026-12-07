package br.com.curriculostar.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;

import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.ai.client.LanguageModel;
import br.com.curriculostar.ai.dto.StarSuggestion;
import br.com.curriculostar.ai.exception.AiFailureException;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.model.ExperienceType;

class StarImprovementAiTest {

	private static final ExperienceData EXPERIENCE = new ExperienceData(ExperienceType.JOB, "Mercado Central",
			"Operadora de caixa", LocalDate.of(2023, 1, 1), null, "Fila grande", null, "Organizei as filas", null);

	private final JsonMapper json = JsonMapper.builder().build();

	@Test
	void validAnswerIsReturnedWithEachFieldCutAt1000Characters() {
		String longText = "a".repeat(1200);
		StarImprovementAi ai = ai(json.writeValueAsString(new StarSuggestion("Situação", "Tarefa", "Ação", longText)));

		StarSuggestion suggestion = json.readValue(ai.improve(EXPERIENCE), StarSuggestion.class);

		assertThat(suggestion.situation()).isEqualTo("Situação");
		assertThat(suggestion.result()).hasSize(1000);
	}

	@Test
	void secondAttemptIsUsedWhenTheFirstIsInvalid() {
		StarImprovementAi ai = ai("isso não é JSON", json.writeValueAsString(new StarSuggestion("S", "T", "A", "R")));

		assertThat(json.readValue(ai.improve(EXPERIENCE), StarSuggestion.class).action()).isEqualTo("A");
	}

	@Test
	void twoInvalidAnswersFail() {
		StarImprovementAi ai = ai("isso não é JSON", "{\"situation\":\"S\"}");

		assertThatThrownBy(() -> ai.improve(EXPERIENCE)).isInstanceOf(AiFailureException.class);
	}

	private StarImprovementAi ai(String... answers) {
		Deque<String> queue = new ArrayDeque<>(List.of(answers));
		LanguageModel model = (instructions, userData, temperature) -> queue.removeFirst();
		return new StarImprovementAi(model, json, new ByteArrayResource("instruções".getBytes(StandardCharsets.UTF_8)));
	}
}
