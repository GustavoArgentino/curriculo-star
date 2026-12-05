package br.com.curriculostar.resume;

final class Texts {

	private Texts() {
	}

	static String textOrNull(String text) {
		return text == null || text.isBlank() ? null : text.trim();
	}
}
