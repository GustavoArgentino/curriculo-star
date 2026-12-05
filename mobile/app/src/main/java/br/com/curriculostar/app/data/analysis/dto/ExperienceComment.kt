package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExperienceComment(
	@SerialName("experience_id") val experienceId: String,
	val title: String,
	val comment: String,
)
