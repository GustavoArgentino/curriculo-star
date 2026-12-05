package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.Serializable

@Serializable
enum class AnalysisStatus { PENDING, PROCESSING, COMPLETED, ERROR }
