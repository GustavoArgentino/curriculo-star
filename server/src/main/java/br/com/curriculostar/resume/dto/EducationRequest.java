package br.com.curriculostar.resume.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record EducationRequest(
		UUID id,

		@NotNull(message = "Informe os dados da formação.")
		@Valid
		EducationData data) implements ItemRequest<EducationData> {
}
