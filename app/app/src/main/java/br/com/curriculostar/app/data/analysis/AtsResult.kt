package br.com.curriculostar.app.data.analysis

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AtsScores(val ats: Int, val completeness: Int, @SerialName("final") val finalScore: Int)

@Serializable
data class AtsCriteria(
	@SerialName("star_clarity") val starClarity: Int,
	@SerialName("measurable_results") val measurableResults: Int,
	@SerialName("keywords") val keywords: Int,
	@SerialName("objective_coherence") val objectiveCoherence: Int,
)

@Serializable
data class AtsExtraction(
	@SerialName("target_role") val targetRole: String,
	val skills: List<String>,
	@SerialName("experience_duration") val experienceDuration: String,
)

@Serializable
data class AtsAdjustment(val target: String, val text: String)

@Serializable
data class ExperienceComment(
	@SerialName("experience_id") val experienceId: String,
	val title: String,
	val comment: String,
)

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
