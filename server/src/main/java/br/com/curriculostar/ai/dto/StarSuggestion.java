package br.com.curriculostar.ai.dto;

public record StarSuggestion(String situation, String task, String action, String result) {

	public boolean complete() {
		return filled(situation) && filled(task) && filled(action) && filled(result);
	}

	private static boolean filled(String text) {
		return text != null && !text.isBlank();
	}
}
