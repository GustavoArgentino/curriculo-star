package br.com.curriculostar.resume.dto;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResumeData(
		@NotBlank(message = "Informe um título.")
		@Size(max = 80, message = "Use no máximo 80 caracteres.")
		String title,

		@NotBlank(message = "Informe o nome completo.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String fullName,

		@Size(max = 80, message = "Use no máximo 80 caracteres.")
		String city,

		@NotBlank(message = "Informe o e-mail.")
		@Email(message = "Informe um e-mail válido.")
		@Size(max = 120, message = "Use no máximo 120 caracteres.")
		String email,

		@Size(max = 20, message = "Use no máximo 20 caracteres.")
		String phone,

		@Size(max = 200, message = "Use no máximo 200 caracteres.")
		String linkedin,

		@Size(max = 500, message = "Use no máximo 500 caracteres.")
		String objective,

		@Size(max = 1000, message = "Use no máximo 1000 caracteres.")
		String education,

		@NotNull(message = "Informe a lista de habilidades.")
		@Size(max = 30, message = "Use no máximo 30 habilidades.")
		List<@NotBlank(message = "A habilidade não pode ficar vazia.") @Size(max = 40, message = "Cada habilidade pode ter no máximo 40 caracteres.") String> skills) {
}
