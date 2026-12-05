package br.com.curriculostar.app.data.experience.dto

import kotlinx.serialization.Serializable

@Serializable
enum class ExperienceType(val label: String) {
	JOB("Emprego"),
	INTERNSHIP("Estágio"),
	ACADEMIC_PROJECT("Projeto acadêmico"),
	VOLUNTEERING("Voluntariado"),
	COURSE("Curso"),
}
