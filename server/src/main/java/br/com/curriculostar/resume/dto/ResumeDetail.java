package br.com.curriculostar.resume.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import br.com.curriculostar.resume.model.Course;
import br.com.curriculostar.resume.model.Education;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.Language;
import br.com.curriculostar.resume.model.Resume;

public record ResumeDetail(UUID id, ResumeData data, List<ExperienceResponse> experiences,
		List<EducationResponse> educations, List<LanguageResponse> languages, List<CourseResponse> courses,
		Instant updatedAt) {

	public static ResumeDetail from(Resume resume, List<Experience> experiences, List<Education> educations,
			List<Language> languages, List<Course> courses) {
		return new ResumeDetail(resume.getId(), resume.data(),
				experiences.stream().map(ExperienceResponse::from).toList(),
				educations.stream().map(EducationResponse::from).toList(),
				languages.stream().map(LanguageResponse::from).toList(),
				courses.stream().map(CourseResponse::from).toList(), resume.getUpdatedAt());
	}
}
