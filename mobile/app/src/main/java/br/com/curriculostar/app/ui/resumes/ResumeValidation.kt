package br.com.curriculostar.app.ui.resumes

enum class ResumeField(val apiName: String, val limit: Int, val required: Boolean = false) {
	TITLE("title", 80, required = true),
	FULL_NAME("fullName", 120, required = true),
	CITY("city", 80),
	EMAIL("email", 120, required = true),
	PHONE("phone", 20),
	LINKEDIN("linkedin", 200),
	OBJECTIVE("objective", 500),
	EDUCATION("education", 1000);

	val showCounter: Boolean get() = limit >= 200
}

const val SKILLS_LIMIT = 30
const val SKILL_LIMIT = 40

const val EMAIL_FORMAT = "^[^@\\s.]+(\\.[^@\\s.]+)*@[^@\\s.]+(\\.[^@\\s.]+)+$"

private val EMAIL_REGEX = Regex(EMAIL_FORMAT)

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
		field == ResumeField.EMAIL && !EMAIL_REGEX.matches(text) -> "Informe um e-mail válido."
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
