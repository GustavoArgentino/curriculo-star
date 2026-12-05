package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class Analysis(
	val id: String,
	val type: String,
	val status: AnalysisStatus,
	val result: JsonElement? = null,
	val error: String? = null,
) {
	val finished: Boolean get() = status == AnalysisStatus.COMPLETED || status == AnalysisStatus.ERROR
}
