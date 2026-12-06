package br.com.curriculostar.resume.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import br.com.curriculostar.resume.model.EducationLevel;

public record EducationData(
		@NotBlank(message = "Informe a instituição.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String institution,

		@NotBlank(message = "Informe o curso ou a área.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String course,

		@NotNull(message = "Escolha o nível da formação.")
		EducationLevel level,

		LocalDate startDate,

		LocalDate endDate) {

	@AssertTrue(message = "A data de fim não pode ser anterior à de início.")
	public boolean isPeriodValid() {
		return startDate == null || endDate == null || !endDate.isBefore(startDate);
	}
}
