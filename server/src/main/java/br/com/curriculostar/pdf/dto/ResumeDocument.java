package br.com.curriculostar.pdf.dto;

import java.util.ArrayList;
import java.util.List;

public record ResumeDocument(
		String name,
		String city,
		String email,
		String phone,
		String linkedin,
		String objective,
		List<DocumentExperience> experiences,
		List<DocumentEducation> educations,
		List<String> skills) {

	public List<String> sections() {
		List<String> sections = new ArrayList<>();
		if (objective != null) {
			sections.add("Objetivo");
		}
		if (!experiences.isEmpty()) {
			sections.add("Experiências");
		}
		if (!educations.isEmpty()) {
			sections.add("Formação");
		}
		if (!skills.isEmpty()) {
			sections.add("Habilidades");
		}
		return sections;
	}
}
