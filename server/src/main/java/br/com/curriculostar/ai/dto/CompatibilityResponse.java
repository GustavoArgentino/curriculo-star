package br.com.curriculostar.ai.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CompatibilityResponse(
		Integer score,
		@JsonProperty("strengths") List<String> strengths,
		List<String> gaps) {

	public static final int MAX_SCORE = 100;

	public boolean valid() {
		return score != null && score >= 0 && score <= MAX_SCORE && strengths != null && gaps != null;
	}
}
