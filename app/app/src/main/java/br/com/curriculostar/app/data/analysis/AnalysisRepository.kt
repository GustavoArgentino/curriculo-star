package br.com.curriculostar.app.data.analysis

import br.com.curriculostar.app.data.remoteCall
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
enum class AnalysisStatus { PENDING, PROCESSING, COMPLETED, ERROR }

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

@Serializable
data class StarSuggestion(val situation: String, val task: String, val action: String, val result: String)

interface AnalysisRepository {
	suspend fun requestImprovement(resumeId: String, experienceId: String): Analysis
	suspend fun search(id: String): Analysis
}

const val POLL_INTERVAL_MS = 2_000L
const val WAIT_LIMIT_MS = 180_000L

suspend fun AnalysisRepository.awaitCompletion(initial: Analysis): Analysis? {
	var current = initial
	var expected = 0L
	while (!current.finished) {
		if (expected >= WAIT_LIMIT_MS) return null
		delay(POLL_INTERVAL_MS)
		expected += POLL_INTERVAL_MS
		current = search(current.id)
	}
	return current
}

interface AnalysisApi {
	@POST("resumes/{resumeId}/experiences/{experienceId}/improvements")
	suspend fun requestImprovement(
		@Path("resumeId") resumeId: String,
		@Path("experienceId") experienceId: String,
	): Analysis

	@GET("analyses/{id}")
	suspend fun search(@Path("id") id: String): Analysis
}

class RemoteAnalysisRepository(private val api: AnalysisApi, private val json: Json) : AnalysisRepository {
	override suspend fun requestImprovement(resumeId: String, experienceId: String) =
		remoteCall(json) { api.requestImprovement(resumeId, experienceId) }

	override suspend fun search(id: String) = remoteCall(json) { api.search(id) }
}
