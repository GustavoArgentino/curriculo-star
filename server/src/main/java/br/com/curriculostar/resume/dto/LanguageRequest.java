package br.com.curriculostar.resume.dto;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record LanguageRequest(
		UUID id,

		@NotNull(message = "Informe os dados do idioma.")
		@Valid
		LanguageData data) implements ItemRequest<LanguageData> {
}
