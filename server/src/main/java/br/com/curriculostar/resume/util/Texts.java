package br.com.curriculostar.resume.util;

public final class Texts {

	private Texts() {
	}

	public static String textOrNull(String text) {
		return text == null || text.isBlank() ? null : text.trim();
	}
}
