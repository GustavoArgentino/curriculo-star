package br.com.curriculostar.ai;

import java.util.List;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonProperty;

record AtsResponse(
		Criteria criteria,
		Extracted extracted,
		@JsonProperty("strengths") List<String> strengths,
		List<String> alerts,
		List<Adjustment> adjustments,
		@JsonProperty("by_experience") List<AiComment> byExperience) {

	record Extracted(
			@JsonProperty("target_role") String targetRole,
			List<String> skills,
			@JsonProperty("experience_duration") String experienceDuration) {
	}

	record Adjustment(String target, String text) {
	}

	record AiComment(String experience, String comment) {
	}

	boolean valid() {
		return criteria != null && criteria.valid()
				&& extracted != null && extracted.targetRole() != null && extracted.skills() != null
				&& extracted.experienceDuration() != null
				&& Stream.of(strengths, alerts, adjustments, byExperience).allMatch(list -> list != null)
				&& adjustments.stream().allMatch(adjustment -> adjustment != null && filled(adjustment.target())
						&& filled(adjustment.text()))
				&& byExperience.stream().allMatch(comment -> comment != null
						&& filled(comment.experience()) && filled(comment.comment()));
	}

	private static boolean filled(String text) {
		return text != null && !text.isBlank();
	}
}
