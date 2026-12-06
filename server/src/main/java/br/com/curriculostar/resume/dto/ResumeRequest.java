package br.com.curriculostar.resume.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResumeRequest(
		@NotNull(message = "Informe os dados do currículo.")
		@Valid
		ResumeData data,

		@NotNull(message = "Informe a lista de experiências.")
		@Size(max = EXPERIENCE_LIMIT, message = "Use no máximo {max} experiências.")
		List<@NotNull(message = "A experiência não pode ficar vazia.") @Valid ExperienceRequest> experiences,

		@NotNull(message = "Informe a lista de formações.")
		@Size(max = EDUCATION_LIMIT, message = "Use no máximo {max} formações.")
		List<@NotNull(message = "A formação não pode ficar vazia.") @Valid EducationRequest> educations,

		@NotNull(message = "Informe a lista de idiomas.")
		@Size(max = LANGUAGE_LIMIT, message = "Use no máximo {max} idiomas.")
		List<@NotNull(message = "O idioma não pode ficar vazio.") @Valid LanguageRequest> languages,

		@NotNull(message = "Informe a lista de cursos.")
		@Size(max = COURSE_LIMIT, message = "Use no máximo {max} cursos.")
		List<@NotNull(message = "O curso não pode ficar vazio.") @Valid CourseRequest> courses) {

	public static final int EXPERIENCE_LIMIT = 20;
	public static final int EDUCATION_LIMIT = 10;
	public static final int LANGUAGE_LIMIT = 10;
	public static final int COURSE_LIMIT = 20;

	public ResumeData dataToSave() {
		return experiences.isEmpty() ? data : data.withNoFormalExperience(false);
	}
}
