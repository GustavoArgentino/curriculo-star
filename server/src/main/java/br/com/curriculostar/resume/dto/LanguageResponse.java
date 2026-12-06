package br.com.curriculostar.resume.dto;

import java.util.UUID;

import br.com.curriculostar.resume.model.Language;

public record LanguageResponse(UUID id, LanguageData data) {

	public static LanguageResponse from(Language language) {
		return new LanguageResponse(language.getId(), language.data());
	}
}
