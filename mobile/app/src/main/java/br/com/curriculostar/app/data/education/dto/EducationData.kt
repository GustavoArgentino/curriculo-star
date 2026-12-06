package br.com.curriculostar.app.data.education.dto

import kotlinx.serialization.Serializable

@Serializable
data class EducationData(
	val institution: String,
	val course: String,
	val level: EducationLevel,
	val startDate: String?,
	val endDate: String?,
)
