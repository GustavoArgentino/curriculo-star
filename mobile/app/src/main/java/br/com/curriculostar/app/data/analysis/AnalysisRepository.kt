package br.com.curriculostar.app.data.analysis

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.remoteCall
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response

interface AnalysisRepository {
	suspend fun requestImprovement(resumeId: String, experienceId: String): Analysis
	suspend fun requestScore(resumeId: String): Analysis
	suspend fun latestScore(resumeId: String): Analysis?
	suspend fun search(id: String): Analysis
	suspend fun requestCompatibility(resumeId: String, jobId: String): Analysis
	suspend fun latestCompatibility(resumeId: String, jobId: String): Analysis?
	suspend fun compatibilityScores(resumeId: String, jobIds: List<String>): Map<String, Int>
}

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
