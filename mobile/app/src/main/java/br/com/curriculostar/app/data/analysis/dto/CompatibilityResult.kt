package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CompatibilityResult(
	val score: Int,
	@SerialName("strengths") val strengths: List<String> = emptyList(),
	val gaps: List<String> = emptyList(),
)
