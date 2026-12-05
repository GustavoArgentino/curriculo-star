package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.ui.common.UiText

data class ExperienceEditorUiState(
	val loading: Boolean = false,
	val loadError: UiText? = null,
	val notFound: Boolean = false,
	val form: ExperienceForm = ExperienceForm(),
	val touchedFields: Set<ExperienceField> = emptySet(),
	val serverErrors: Map<ExperienceField, String> = emptyMap(),
	val saving: Boolean = false,
	val saveError: UiText? = null,
	val saved: Boolean = false,
	val savedForm: ExperienceForm? = null,
	val improvement: ImprovementUiState = ImprovementUiState.Ready,
) {
	val hasUnsavedChanges: Boolean
		get() = savedForm != null && form != savedForm

	val canImproveWithAi: Boolean
		get() = savedForm != null && !hasUnsavedChanges && !saving &&
			improvement !is ImprovementUiState.Processing

	val visibleErrors: Map<ExperienceField, UiText>
		get() = serverErrors.mapValues { UiText.Plain(it.value) } + form.errors().filterKeys { it in touchedFields }

	val canSave: Boolean
		get() = !loading && loadError == null && !notFound && !saving &&
			form.errors().isEmpty() && serverErrors.isEmpty()
}
