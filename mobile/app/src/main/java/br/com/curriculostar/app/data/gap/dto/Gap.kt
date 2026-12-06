package br.com.curriculostar.app.data.gap.dto

import kotlinx.serialization.Serializable

@Serializable
data class Gap(
	val where: String,
	val experienceId: String? = null,
	val educationId: String? = null,
	val courseId: String? = null,
	val field: String,
	val excerpt: String,
)
