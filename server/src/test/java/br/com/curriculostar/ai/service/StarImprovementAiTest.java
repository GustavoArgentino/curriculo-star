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
			"Operadora de caixa", LocalDate.of(2023, 1, 1), null, "Atendia no caixa e organizei as filas.");

	private final JsonMapper json = JsonMapper.builder().build();

	@Test
	void validAnswerIsReturnedCutAtTheDescriptionLimit() {
		String longText = "a".repeat(ExperienceData.DESCRIPTION_LIMIT + 200);
		StarImprovementAi ai = ai(json.writeValueAsString(new StarSuggestion(longText)));

		StarSuggestion suggestion = json.readValue(ai.improve(EXPERIENCE), StarSuggestion.class);

		assertThat(suggestion.description()).hasSize(ExperienceData.DESCRIPTION_LIMIT);
	}

	@Test
	void secondAttemptIsUsedWhenTheFirstIsInvalid() {
		StarImprovementAi ai = ai("isso não é JSON", json.writeValueAsString(new StarSuggestion("Organizei as filas.")));

		assertThat(json.readValue(ai.improve(EXPERIENCE), StarSuggestion.class).description())
				.isEqualTo("Organizei as filas.");
	}

	@Test
	void twoInvalidAnswersFail() {
		StarImprovementAi ai = ai("isso não é JSON", "{\"description\":\"\"}");

		assertThatThrownBy(() -> ai.improve(EXPERIENCE)).isInstanceOf(AiFailureException.class);
	}

	private StarImprovementAi ai(String... answers) {
		Deque<String> queue = new ArrayDeque<>(List.of(answers));
		LanguageModel model = (instructions, userData, temperature) -> queue.removeFirst();
		return new StarImprovementAi(model, json, new ByteArrayResource("instruções".getBytes(StandardCharsets.UTF_8)));
	}
}
