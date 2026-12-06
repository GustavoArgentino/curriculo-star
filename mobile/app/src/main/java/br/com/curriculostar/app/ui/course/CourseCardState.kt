package br.com.curriculostar.app.ui.course

data class CourseCardState(
	val key: Int,
	val id: String?,
	val form: CourseForm,
	val touchedFields: Set<CourseField> = emptySet(),
	val serverErrors: Map<CourseField, String> = emptyMap(),
) {
	val visibleErrors: Map<CourseField, String>
		get() = serverErrors + form.errors().filterKeys { it in touchedFields }

	val valid: Boolean
		get() = form.errors().isEmpty() && serverErrors.isEmpty()
}
