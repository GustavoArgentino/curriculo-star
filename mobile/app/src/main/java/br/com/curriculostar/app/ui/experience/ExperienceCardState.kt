package br.com.curriculostar.app.ui.experience

data class ExperienceCardState(
	val key: Int,
	val id: String?,
	val form: ExperienceForm,
	val expanded: Boolean,
	val touchedFields: Set<ExperienceField> = emptySet(),
	val serverErrors: Map<ExperienceField, String> = emptyMap(),
) {
	val visibleErrors: Map<ExperienceField, String>
		get() = serverErrors + form.errors().filterKeys { it in touchedFields }

	val valid: Boolean
		get() = form.errors().isEmpty() && serverErrors.isEmpty()
}
