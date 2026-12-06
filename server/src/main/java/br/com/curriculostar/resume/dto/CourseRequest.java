package br.com.curriculostar.resume.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
		UUID id,

		@NotNull(message = "Informe os dados do curso.")
		@Valid
		CourseData data) implements ItemRequest<CourseData> {
}
