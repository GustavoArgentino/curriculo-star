package br.com.curriculostar.resume.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import br.com.curriculostar.resume.model.Education;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.Resume;

public record ResumeDetail(UUID id, ResumeData data, List<ExperienceResponse> experiences,
		List<EducationResponse> educations, Instant updatedAt) {

	public static ResumeDetail from(Resume resume, List<Experience> experiences, List<Education> educations) {
		return new ResumeDetail(resume.getId(), resume.data(),
				experiences.stream().map(ExperienceResponse::from).toList(),
				educations.stream().map(EducationResponse::from).toList(), resume.getUpdatedAt());
	}
}
