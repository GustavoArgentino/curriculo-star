package br.com.curriculostar.resume.dto;

import java.util.UUID;

import br.com.curriculostar.resume.model.Experience;

public record ExperienceResponse(UUID id, ExperienceData data) {

	public static ExperienceResponse from(Experience experience) {
		return new ExperienceResponse(experience.getId(), experience.data());
	}
}
