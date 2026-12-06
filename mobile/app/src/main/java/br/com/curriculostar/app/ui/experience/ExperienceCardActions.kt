package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.data.experience.dto.ExperienceType
import java.time.LocalDate

interface ExperienceCardActions {
	fun toggleExperience(key: Int)
	fun removeExperience(key: Int)
	fun chooseExperienceType(key: Int, type: ExperienceType)
	fun changeExperience(key: Int, field: ExperienceField, value: String)
	fun chooseExperienceStart(key: Int, date: LocalDate)
	fun chooseExperienceEnd(key: Int, date: LocalDate)
	fun markExperienceAsCurrent(key: Int, current: Boolean)
	fun improveExperience(key: Int)
}
