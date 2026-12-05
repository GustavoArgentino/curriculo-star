package br.com.curriculostar.ai.dto;

public record StarSuggestion(String description) {

	public boolean complete() {
		return description != null && !description.isBlank();
	}
}
