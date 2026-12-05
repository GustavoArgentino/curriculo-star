package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AtsExtraction(
	@SerialName("target_role") val targetRole: String,
	val skills: List<String>,
	@SerialName("experience_duration") val experienceDuration: String,
)
