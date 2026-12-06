package br.com.curriculostar.app.ui.education

data class EducationCardState(
	val key: Int,
	val id: String?,
	val form: EducationForm,
	val touchedFields: Set<EducationField> = emptySet(),
	val serverErrors: Map<EducationField, String> = emptyMap(),
) {
	val visibleErrors: Map<EducationField, String>
		get() = serverErrors + form.errors().filterKeys { it in touchedFields }

	val valid: Boolean
		get() = form.errors().isEmpty() && serverErrors.isEmpty()
}
