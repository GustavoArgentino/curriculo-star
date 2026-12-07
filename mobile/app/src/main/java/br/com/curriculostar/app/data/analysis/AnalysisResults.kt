package br.com.curriculostar.app.data.analysis

import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AtsResult
import br.com.curriculostar.app.data.analysis.dto.CompatibilityResult
import br.com.curriculostar.app.data.analysis.dto.StarSuggestion
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

private val resultJson = Json { ignoreUnknownKeys = true }

/** Converts the analysis result to its type. Returns null when the result is missing or has an unexpected format. */
private fun <T> Analysis.resultAs(serializer: KSerializer<T>): T? =
	result?.let { runCatching { resultJson.decodeFromJsonElement(serializer, it) }.getOrNull() }

fun Analysis.atsResult(): AtsResult? = resultAs(AtsResult.serializer())

fun Analysis.compatibilityResult(): CompatibilityResult? = resultAs(CompatibilityResult.serializer())

fun Analysis.starSuggestion(): StarSuggestion? = resultAs(StarSuggestion.serializer())
