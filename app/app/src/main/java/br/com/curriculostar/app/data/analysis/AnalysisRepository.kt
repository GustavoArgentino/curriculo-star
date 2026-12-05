package br.com.curriculostar.app.data.analysis

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.remoteCall
import kotlinx.coroutines.delay
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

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

@Serializable
data class CompatibilityResult(
	val score: Int,
	@SerialName("strengths") val strengths: List<String> = emptyList(),
	val gaps: List<String> = emptyList(),
)

@Serializable
data class CompatibilityScore(val jobId: String, val score: Int)

interface AnalysisRepository {
	suspend fun requestImprovement(resumeId: String, experienceId: String): Analysis
	suspend fun requestScore(resumeId: String): Analysis
	suspend fun latestScore(resumeId: String): Analysis?
	suspend fun search(id: String): Analysis
	suspend fun requestCompatibility(resumeId: String, jobId: String): Analysis
	suspend fun latestCompatibility(resumeId: String, jobId: String): Analysis?
	suspend fun compatibilityScores(resumeId: String, jobIds: List<String>): Map<String, Int>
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

	@POST("resumes/{resumeId}/jobs/{jobId}/compatibility")
	suspend fun requestCompatibility(
		@Path("resumeId") resumeId: String,
		@Path("jobId") jobId: String,
	): Analysis

	@GET("resumes/{resumeId}/jobs/{jobId}/compatibility/latest")
	suspend fun latestCompatibility(
		@Path("resumeId") resumeId: String,
		@Path("jobId") jobId: String,
	): Response<Analysis>

	@GET("resumes/{resumeId}/compatibilities")
	suspend fun compatibilityScores(
		@Path("resumeId") resumeId: String,
		@Query("jobIds") jobIds: String,
	): List<CompatibilityScore>
}

class RemoteAnalysisRepository(private val api: AnalysisApi, private val json: Json) : AnalysisRepository {
	override suspend fun requestImprovement(resumeId: String, experienceId: String) =
		remoteCall(json) { api.requestImprovement(resumeId, experienceId) }

	override suspend fun requestScore(resumeId: String) = remoteCall(json) { api.requestScore(resumeId) }

	override suspend fun latestScore(resumeId: String): Analysis? = remoteCall(json) {
		bodyOrNull(api.latestScore(resumeId))
	}

	override suspend fun search(id: String) = remoteCall(json) { api.search(id) }

	override suspend fun requestCompatibility(resumeId: String, jobId: String) =
		remoteCall(json) { api.requestCompatibility(resumeId, jobId) }

	override suspend fun latestCompatibility(resumeId: String, jobId: String): Analysis? = remoteCall(json) {
		bodyOrNull(api.latestCompatibility(resumeId, jobId))
	}

	override suspend fun compatibilityScores(resumeId: String, jobIds: List<String>): Map<String, Int> {
		if (jobIds.isEmpty()) return emptyMap()
		return remoteCall(json) {
			api.compatibilityScores(resumeId, jobIds.joinToString(",")).associate { it.jobId to it.score }
		}
	}

	private fun bodyOrNull(response: Response<Analysis>): Analysis? {
		if (!response.isSuccessful) throw HttpException(response)
		return response.body()
	}
}
