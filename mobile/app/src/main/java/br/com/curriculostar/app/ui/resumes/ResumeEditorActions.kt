package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.ui.course.CourseCardActions
import br.com.curriculostar.app.ui.education.EducationCardActions
import br.com.curriculostar.app.ui.experience.ExperienceCardActions
import br.com.curriculostar.app.ui.language.LanguageCardActions

interface ResumeEditorActions : ExperienceCardActions, EducationCardActions, LanguageCardActions,
	CourseCardActions {
	fun load()
	fun change(field: ResumeField, value: String)
	fun addSkill(text: String): Boolean
	fun removeSkill(skill: String)
	fun addExperience()
	fun markNoFormalExperience(marked: Boolean)
	fun addEducation()
	fun addLanguage()
	fun addCourse()
	fun acceptImprovement()
	fun discardImprovement()
	fun save()
	fun cardFocused()
}
