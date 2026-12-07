package br.com.curriculostar.resume.model;

public enum ExperienceType {
	JOB("Emprego"),
	INTERNSHIP("Estágio"),
	ACADEMIC_PROJECT("Projeto acadêmico"),
	VOLUNTEERING("Voluntariado"),
	COURSE("Curso");

	private final String label;

	ExperienceType(String label) {
		this.label = label;
	}

	public String label() {
		return label;
	}
}
