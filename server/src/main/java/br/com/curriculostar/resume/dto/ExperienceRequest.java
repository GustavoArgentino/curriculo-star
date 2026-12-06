package br.com.curriculostar.resume.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ExperienceRequest(
		UUID id,

		@NotNull(message = "Informe os dados da experiência.")
		@Valid
		ExperienceData data) implements ItemRequest<ExperienceData> {
}
