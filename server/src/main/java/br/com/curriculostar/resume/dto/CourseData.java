package br.com.curriculostar.resume.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseData(
		@NotBlank(message = "Informe o nome do curso.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String name,

		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String institution,

		@Min(value = 1950, message = "Informe um ano a partir de 1950.")
		Integer year,

		@Positive(message = "A carga horária deve ser maior que zero.")
		Integer hours) {
}
