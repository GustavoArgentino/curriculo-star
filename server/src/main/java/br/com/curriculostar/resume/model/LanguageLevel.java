package br.com.curriculostar.resume.model;

public enum LanguageLevel {
	BASIC("Básico"),
	INTERMEDIATE("Intermediário"),
	ADVANCED("Avançado"),
	FLUENT("Fluente"),
	NATIVE("Nativo");

	private final String label;

	LanguageLevel(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}
}
