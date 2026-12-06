package br.com.curriculostar.resume.model;

public enum EducationLevel {
	HIGH_SCHOOL("Ensino médio"),
	TECHNICAL("Técnico"),
	TECHNOLOGIST("Tecnólogo"),
	BACHELOR("Graduação"),
	POSTGRADUATE("Pós-graduação");

	private final String label;

	EducationLevel(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}
}
