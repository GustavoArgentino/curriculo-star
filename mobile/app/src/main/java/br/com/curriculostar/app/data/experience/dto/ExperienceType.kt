package br.com.curriculostar.app.data.experience.dto

import kotlinx.serialization.Serializable

@Serializable
enum class ExperienceType {
	JOB,
	INTERNSHIP,
	ACADEMIC_PROJECT,
	VOLUNTEERING,
	COURSE,
}
