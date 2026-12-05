package br.com.curriculostar.ai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

record CompatibilityResult(
		int score,
		@JsonProperty("strengths") List<String> strengths,
		List<String> gaps) {
}
