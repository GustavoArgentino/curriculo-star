package br.com.curriculostar.app.ui.resumes

interface ResumeEditorActions {
	fun load()
	fun change(field: ResumeField, value: String)
	fun addSkill(text: String): Boolean
	fun removeSkill(skill: String)
	fun save()
}
