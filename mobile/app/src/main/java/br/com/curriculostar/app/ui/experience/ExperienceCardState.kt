package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.ui.common.UiText

data class ExperienceCardState(
	val key: Int,
	val id: String?,
	val form: ExperienceForm,
	val expanded: Boolean,
	val touchedFields: Set<ExperienceField> = emptySet(),
	val serverErrors: Map<ExperienceField, String> = emptyMap(),
) {
	val visibleErrors: Map<ExperienceField, UiText>
		get() = serverErrors.mapValues { UiText.Plain(it.value) } + if (touchedFields.isEmpty()) emptyMap() else form.errors()

	val valid: Boolean
		get() = form.errors().isEmpty() && serverErrors.isEmpty()
}
