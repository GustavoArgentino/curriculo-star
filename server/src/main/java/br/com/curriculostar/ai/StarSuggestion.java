package br.com.curriculostar.ai;

public record StarSuggestion(String situation, String task, String action, String result) {

	boolean complete() {
		return situation != null && task != null && action != null && result != null;
	}
}
