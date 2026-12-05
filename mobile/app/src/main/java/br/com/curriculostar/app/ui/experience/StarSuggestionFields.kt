package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.data.analysis.dto.StarSuggestion

val STAR_SUGGESTION_FIELDS = listOf(
	ExperienceField.SITUATION,
	ExperienceField.TASK,
	ExperienceField.ACTION,
	ExperienceField.RESULT,
)

fun StarSuggestion.value(field: ExperienceField): String = when (field) {
	ExperienceField.SITUATION -> situation
	ExperienceField.TASK -> task
	ExperienceField.ACTION -> action
	ExperienceField.RESULT -> result
	else -> error("$field is not a STAR field")
}
