package br.com.curriculostar.resume.dto;

import java.util.UUID;

import br.com.curriculostar.resume.model.Education;

public record EducationResponse(UUID id, EducationData data) {

	public static EducationResponse from(Education education) {
		return new EducationResponse(education.getId(), education.data());
	}
}
