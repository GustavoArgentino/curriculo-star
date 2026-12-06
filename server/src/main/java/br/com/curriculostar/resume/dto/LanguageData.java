package br.com.curriculostar.resume.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import br.com.curriculostar.resume.model.LanguageLevel;

public record LanguageData(
		@NotBlank(message = "Informe o idioma.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String name,

		@NotNull(message = "Escolha o nível do idioma.")
		LanguageLevel level) {
}
