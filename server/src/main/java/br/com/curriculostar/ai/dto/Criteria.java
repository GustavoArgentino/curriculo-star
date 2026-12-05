package br.com.curriculostar.ai.dto;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Criteria(
		@JsonProperty("star_clarity") Integer starClarity,
		@JsonProperty("measurable_results") Integer measurableResults,
		@JsonProperty("keywords") Integer keywords,
		@JsonProperty("objective_coherence") Integer objectiveCoherence) {

	public static final int MAX = 25;

	public boolean valid() {
		return values().allMatch(value -> value != null && value >= 0 && value <= MAX);
	}

	public int sum() {
		return values().mapToInt(Integer::intValue).sum();
	}

	private Stream<Integer> values() {
		return Stream.of(starClarity, measurableResults, keywords, objectiveCoherence);
	}
}
