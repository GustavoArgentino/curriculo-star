package br.com.curriculostar.app.data.analysis

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.remoteCall
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.HttpException
import retrofit2.Response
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
	suspend fun requestScore(resumeId: String): Analysis
	suspend fun latestScore(resumeId: String): Analysis?
	suspend fun search(id: String): Analysis
}

const val AI_TIMED_OUT = "A IA demorou mais que o esperado. Tente de novo."
const val AI_BAD_FORMAT = "A IA respondeu de um jeito inesperado. Tente de novo."


const val POLL_INTERVAL_MS = 2_000L
const val WAIT_LIMIT_MS = 180_000L
private const val TOLERATED_CONSECUTIVE_FAILURES = 3

suspend fun AnalysisRepository.awaitCompletion(initial: Analysis): Analysis? {
	var current = initial
	var expected = 0L
	var consecutiveFailures = 0
	while (!current.finished) {
		if (expected >= WAIT_LIMIT_MS) return null
		delay(POLL_INTERVAL_MS)
		expected += POLL_INTERVAL_MS
		try {
			current = search(current.id)
			consecutiveFailures = 0
		} catch (e: NetworkError) {
			if (++consecutiveFailures >= TOLERATED_CONSECUTIVE_FAILURES) throw e
		}
	}
	return current
}

interface AnalysisApi {
	@POST("resumes/{resumeId}/experiences/{experienceId}/improvements")
	suspend fun requestImprovement(
		@Path("resumeId") resumeId: String,
		@Path("experienceId") experienceId: String,
	): Analysis

	@POST("resumes/{resumeId}/scores")
	suspend fun requestScore(@Path("resumeId") resumeId: String): Analysis

	@GET("resumes/{resumeId}/scores/latest")
	suspend fun latestScore(@Path("resumeId") resumeId: String): Response<Analysis>

	@GET("analyses/{id}")
	suspend fun search(@Path("id") id: String): Analysis
}

class RemoteAnalysisRepository(private val api: AnalysisApi, private val json: Json) : AnalysisRepository {
	override suspend fun requestImprovement(resumeId: String, experienceId: String) =
		remoteCall(json) { api.requestImprovement(resumeId, experienceId) }

	override suspend fun requestScore(resumeId: String) = remoteCall(json) { api.requestScore(resumeId) }

	override suspend fun latestScore(resumeId: String): Analysis? = remoteCall(json) {
		val response = api.latestScore(resumeId)
		if (!response.isSuccessful) throw HttpException(response)
		response.body()
	}

	override suspend fun search(id: String) = remoteCall(json) { api.search(id) }
}
