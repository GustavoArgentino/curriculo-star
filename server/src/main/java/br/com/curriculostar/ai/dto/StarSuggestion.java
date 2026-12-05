package br.com.curriculostar.ai.dto;

public record StarSuggestion(String situation, String task, String action, String result) {

	public boolean complete() {
		return situation != null && task != null && action != null && result != null;
	}
}
