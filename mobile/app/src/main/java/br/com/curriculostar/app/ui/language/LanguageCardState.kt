package br.com.curriculostar.app.ui.language

data class LanguageCardState(
	val key: Int,
	val id: String?,
	val form: LanguageForm,
	val touchedFields: Set<LanguageField> = emptySet(),
	val serverErrors: Map<LanguageField, String> = emptyMap(),
) {
	val visibleErrors: Map<LanguageField, String>
		get() = serverErrors + form.errors().filterKeys { it in touchedFields }

	val valid: Boolean
		get() = form.errors().isEmpty() && serverErrors.isEmpty()
}
