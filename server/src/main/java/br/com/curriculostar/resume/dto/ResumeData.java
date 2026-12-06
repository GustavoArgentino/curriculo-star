package br.com.curriculostar.resume.dto;

import java.util.List;

import java.util.Locale;
import java.util.Objects;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResumeData(
		@NotBlank(message = "Informe um título.")
		@Size(max = TITLE_LIMIT, message = "Use no máximo {max} caracteres.")
		String title,

		@NotBlank(message = "Informe o nome completo.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String fullName,

		@Size(max = 80, message = "Use no máximo 80 caracteres.")
		String city,

		@NotBlank(message = "Informe o e-mail.")
		@Pattern(regexp = ResumeData.EMAIL_FORMAT, message = "Informe um e-mail válido.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String email,

		@Size(max = 20, message = "Use no máximo 20 caracteres.")
		String phone,

		@Size(max = 200, message = "Use no máximo 200 caracteres.")
		String linkedin,

		@Size(max = 500, message = "Use no máximo 500 caracteres.")
		String objective,

		@NotNull(message = "Informe a lista de habilidades.")
		@Size(max = 30, message = "Use no máximo 30 habilidades.")
		List<@NotBlank(message = "A habilidade não pode ficar vazia.") @Size(max = 40, message = "Cada habilidade pode ter no máximo 40 caracteres.") String> skills,

		boolean noFormalExperience) {

	public static final String EMAIL_FORMAT = "^[^@\\s.]+(\\.[^@\\s.]+)*@[^@\\s.]+(\\.[^@\\s.]+)+$";

	public static final int TITLE_LIMIT = 80;

	private static final String COPY_SUFFIX = " (cópia)";

	public ResumeData asCopy() {
		int space = TITLE_LIMIT - COPY_SUFFIX.length();
		String base = title.codePointCount(0, title.length()) > space
				? title.substring(0, title.offsetByCodePoints(0, space)).trim()
				: title;
		return withTitle(base + COPY_SUFFIX);
	}

	public ResumeData withTitle(String newTitle) {
		return new ResumeData(newTitle, fullName, city, email, phone, linkedin, objective, skills, noFormalExperience);
	}

	public ResumeData withNoFormalExperience(boolean marked) {
		return new ResumeData(title, fullName, city, email, phone, linkedin, objective, skills, marked);
	}

	@AssertTrue(message = "Essa habilidade já está na lista.")
	public boolean isSkillsWithoutDuplicates() {
		if (skills == null) {
			return true;
		}
		List<String> normalized = skills.stream()
				.filter(Objects::nonNull)
				.map(skill -> skill.trim().toLowerCase(Locale.ROOT))
				.toList();
		return normalized.stream().distinct().count() == normalized.size();
	}
}
