package br.com.curriculostar.app.ui.resumes

enum class ResumeField(val limit: Int, val required: Boolean = false) {
	TITLE(80, required = true),
	FULL_NAME(120, required = true),
	CITY(80),
	EMAIL(120, required = true),
	PHONE(20),
	LINKEDIN(200),
	OBJECTIVE(500),
	EDUCATION(1000),
}

const val SKILLS_LIMIT = 30
const val SKILL_LIMIT = 40

private val EMAIL_FORMAT = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

private val REQUIRED_MESSAGE = mapOf(
	ResumeField.TITLE to "Informe um título.",
	ResumeField.FULL_NAME to "Informe o nome completo.",
	ResumeField.EMAIL to "Informe o e-mail.",
)

fun validateField(field: ResumeField, value: String): String? {
	val text = value.trim()
	return when {
		field.required && text.isEmpty() -> REQUIRED_MESSAGE.getValue(field)
		text.length > field.limit -> "Use no máximo ${field.limit} caracteres."
		field == ResumeField.EMAIL && !EMAIL_FORMAT.matches(text) -> "Informe um e-mail válido."
		else -> null
	}
}

fun validateNewSkill(skill: String, current: List<String>): String? = when {
	skill.isEmpty() -> "Digite a habilidade antes de adicionar."
	skill.length > SKILL_LIMIT -> "Cada habilidade pode ter no máximo $SKILL_LIMIT caracteres."
	current.any { it.equals(skill, ignoreCase = true) } -> "Essa habilidade já está na lista."
	current.size >= SKILLS_LIMIT -> "Use no máximo $SKILLS_LIMIT habilidades."
	else -> null
}
