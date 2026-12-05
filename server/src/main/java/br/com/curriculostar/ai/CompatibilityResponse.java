package br.com.curriculostar.ai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

record CompatibilityResponse(
		Integer score,
		@JsonProperty("strengths") List<String> strengths,
		List<String> gaps) {

	static final int MAX_SCORE = 100;

	boolean valid() {
		return score != null && score >= 0 && score <= MAX_SCORE && strengths != null && gaps != null;
	}
}
