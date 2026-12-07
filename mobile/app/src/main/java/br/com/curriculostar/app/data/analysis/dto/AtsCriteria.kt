package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AtsCriteria(
	@SerialName("star_clarity") val starClarity: Int,
	@SerialName("measurable_results") val measurableResults: Int,
	@SerialName("keywords") val keywords: Int,
	@SerialName("objective_coherence") val objectiveCoherence: Int,
)
