package br.com.curriculostar.resume.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import br.com.curriculostar.resume.model.ExperienceType;

public record ExperienceData(
		@NotNull(message = "Escolha o tipo da experiência.")
		ExperienceType type,

		@NotBlank(message = "Informe a organização.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String organization,

		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String role,

		@NotNull(message = "Informe a data de início.")
		LocalDate startDate,

		LocalDate endDate,

		@Size(max = 1000, message = "Use no máximo 1000 caracteres.")
		String situation,

		@Size(max = 1000, message = "Use no máximo 1000 caracteres.")
		String task,

		@Size(max = 1000, message = "Use no máximo 1000 caracteres.")
		String action,

		@Size(max = 1000, message = "Use no máximo 1000 caracteres.")
		String result) {

	@AssertTrue(message = "A data de fim não pode ser anterior à de início.")
	public boolean isPeriodValid() {
		return startDate == null || endDate == null || !endDate.isBefore(startDate);
	}
}
