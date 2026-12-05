package br.com.curriculostar.ai.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CompatibilityResult(
		int score,
		@JsonProperty("strengths") List<String> strengths,
		List<String> gaps) {
}
