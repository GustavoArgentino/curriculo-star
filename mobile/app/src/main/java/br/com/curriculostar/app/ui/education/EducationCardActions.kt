package br.com.curriculostar.app.ui.education

import br.com.curriculostar.app.data.education.dto.EducationLevel
import java.time.LocalDate

interface EducationCardActions {
	fun removeEducation(key: Int)
	fun chooseEducationLevel(key: Int, level: EducationLevel)
	fun changeEducation(key: Int, field: EducationField, value: String)
	fun chooseEducationStart(key: Int, date: LocalDate?)
	fun chooseEducationEnd(key: Int, date: LocalDate?)
}
