package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.Serializable

@Serializable
data class CompatibilityScore(val jobId: String, val score: Int)
