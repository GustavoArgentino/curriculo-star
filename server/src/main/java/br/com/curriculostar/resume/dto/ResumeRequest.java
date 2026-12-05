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
		List<@NotNull(message = "A experiência não pode ficar vazia.") @Valid ExperienceRequest> experiences) {

	public static final int EXPERIENCE_LIMIT = 20;
}
