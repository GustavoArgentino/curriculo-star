package br.com.curriculostar.resume;

import java.util.UUID;

public record ExperienceResponse(UUID id, ExperienceData data) {

	static ExperienceResponse from(Experience experience) {
		return new ExperienceResponse(experience.getId(), experience.data());
	}
}
