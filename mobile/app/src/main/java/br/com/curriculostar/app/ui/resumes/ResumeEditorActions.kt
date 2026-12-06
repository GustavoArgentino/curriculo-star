package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.ui.education.EducationCardActions
import br.com.curriculostar.app.ui.experience.ExperienceCardActions

interface ResumeEditorActions : ExperienceCardActions, EducationCardActions {
	fun load()
	fun change(field: ResumeField, value: String)
	fun addSkill(text: String): Boolean
	fun removeSkill(skill: String)
	fun addExperience()
	fun addEducation()
	fun acceptImprovement()
	fun discardImprovement()
	fun save()
}
