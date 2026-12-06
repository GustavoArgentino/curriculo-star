package br.com.curriculostar.resume.dto;

import java.time.Year;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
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
		@Max(value = 10000, message = "Use no máximo 10000 horas.")
		Integer hours) {

	@AssertTrue(message = "O ano não pode estar no futuro.")
	public boolean isYearValid() {
		return year == null || year <= Year.now().getValue();
	}
}
