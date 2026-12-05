package br.com.curriculostar.ai.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.ai.client.LanguageModel;
import br.com.curriculostar.ai.dto.StarSuggestion;
import br.com.curriculostar.ai.exception.AiFailureException;
import br.com.curriculostar.resume.dto.ExperienceData;

@Component
public class StarImprovementAi {

	private static final Logger log = LoggerFactory.getLogger(StarImprovementAi.class);

	private static final double TEMPERATURE = 0.5;
	private static final int ATTEMPTS = 2;
	private static final int DESCRIPTION_LIMIT = ExperienceData.DESCRIPTION_LIMIT;

	private final LanguageModel model;
	private final JsonMapper json;
	private final String instructions;

	public StarImprovementAi(LanguageModel model, JsonMapper json,
			@Value("classpath:prompts/star-improvement.st") Resource prompt) {
		this.model = model;
		this.json = json;
		try {
			this.instructions = prompt.getContentAsString(StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public String improve(ExperienceData experience) {
		String escapedData = json.writeValueAsString(fieldsOf(experience))
				.replace("<", "\\u003c")
				.replace(">", "\\u003e");
		String data = "<user_experience>\n" + escapedData + "\n</user_experience>";
		for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
			String response = model.respondInJson(instructions, data, TEMPERATURE);
			try {
				StarSuggestion suggestion = json.readValue(response, StarSuggestion.class);
				if (suggestion != null && suggestion.complete()) {
					return json.writeValueAsString(limited(suggestion));
				}
				log.warn("Incomplete AI response on attempt {}", attempt);
			} catch (JacksonException e) {
				log.warn("Malformed AI response on attempt {}", attempt);
			}
		}
		throw new AiFailureException("A IA não respondeu no formato esperado. Tente de novo.", null);
	}

	private static Map<String, String> fieldsOf(ExperienceData experience) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("type", experience.type().name());
		fields.put("organization", experience.organization());
		fields.put("role", textOrEmpty(experience.role()));
		fields.put("description", textOrEmpty(experience.description()));
		return fields;
	}

	private static StarSuggestion limited(StarSuggestion suggestion) {
		return new StarSuggestion(truncate(suggestion.description()));
	}

	private static String truncate(String text) {
		String clean = text.strip();
		return clean.codePointCount(0, clean.length()) <= DESCRIPTION_LIMIT
				? clean
				: clean.substring(0, clean.offsetByCodePoints(0, DESCRIPTION_LIMIT)).strip();
	}

	private static String textOrEmpty(String text) {
		return text == null ? "" : text;
	}
}
