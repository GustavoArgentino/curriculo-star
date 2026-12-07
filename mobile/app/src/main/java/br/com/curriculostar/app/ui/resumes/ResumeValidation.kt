package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.R
import br.com.curriculostar.app.ui.common.UiText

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
	ResumeField.TITLE to R.string.resume_title_required,
	ResumeField.FULL_NAME to R.string.resume_full_name_required,
	ResumeField.EMAIL to R.string.resume_email_required,
)

fun validateField(field: ResumeField, value: String): UiText? {
	val text = value.trim()
	return when {
		field.required && text.isEmpty() -> UiText.Resource(REQUIRED_MESSAGE.getValue(field))
		text.length > field.limit -> UiText.Resource(R.string.field_too_long, listOf(field.limit))
		field == ResumeField.EMAIL && !EMAIL_REGEX.matches(text) -> UiText.Resource(R.string.email_invalid)
		else -> null
	}
}

fun validateNewSkill(skill: String, current: List<String>): UiText? = when {
	skill.isEmpty() -> UiText.Resource(R.string.skill_empty)
	skill.length > SKILL_LIMIT -> UiText.Resource(R.string.skill_too_long, listOf(SKILL_LIMIT))
	current.any { it.equals(skill, ignoreCase = true) } -> UiText.Resource(R.string.skill_duplicate)
	current.size >= SKILLS_LIMIT -> UiText.Resource(R.string.skills_too_many, listOf(SKILLS_LIMIT))
	else -> null
}
