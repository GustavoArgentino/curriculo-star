package br.com.curriculostar.app.data.experience.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExperienceData(
	val type: ExperienceType,
	val organization: String,
	val role: String?,
	val startDate: String,
	val endDate: String?,
	val description: String?,
)
