package br.com.curriculostar.ai.dto;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AtsResult(
		Scores scores,
		Criteria criteria,
		AtsResponse.Extracted extracted,
		@JsonProperty("strengths") List<String> strengths,
		List<String> alerts,
		List<AtsResponse.Adjustment> adjustments,
		@JsonProperty("by_experience") List<ExperienceComment> byExperience) {

	public record ExperienceComment(
			@JsonProperty("experience_id") UUID experienceId,
			String title,
			String comment) {
	}
}
