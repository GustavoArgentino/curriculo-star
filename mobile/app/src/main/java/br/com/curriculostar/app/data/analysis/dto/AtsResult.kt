package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AtsResult(
	val scores: AtsScores,
	val criteria: AtsCriteria,
	val extracted: AtsExtraction,
	@SerialName("strengths") val strengths: List<String>,
	val alerts: List<String>,
	val adjustments: List<AtsAdjustment>,
	@SerialName("by_experience") val byExperience: List<ExperienceComment>,
)
