package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.data.experience.dto.ExperienceType
import java.time.LocalDate

interface ExperienceEditorActions {
	fun load()
	fun chooseType(type: ExperienceType)
	fun change(field: ExperienceField, value: String)
	fun chooseStartDate(data: LocalDate)
	fun chooseEndDate(data: LocalDate)
	fun markAsCurrent(current: Boolean)
	fun save()
	fun improveWithAi()
	fun acceptSuggestion(field: ExperienceField)
	fun acceptAll()
	fun discardSuggestion()
	fun completeSuggestion()
}
