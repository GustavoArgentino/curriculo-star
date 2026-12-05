package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AtsScores(val ats: Int, val completeness: Int, @SerialName("final") val finalScore: Int)
