package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

class FakeAnalysisRepository : AnalysisRepository {

	val requests = mutableListOf<Pair<String, String>>()
	var statusResponses: ArrayDeque<Analysis> = ArrayDeque()
	var requestFailure: NetworkError? = null
	var searchFailures = 0
	private var latest: Analysis? = null

	override suspend fun requestImprovement(resumeId: String, experienceId: String): Analysis {
		requestFailure?.let { throw it }
		requests += resumeId to experienceId
		return Analysis(id = "a1", type = "STAR_IMPROVEMENT", status = AnalysisStatus.PENDING).also { latest = it }
	}

	override suspend fun search(id: String): Analysis {
		if (searchFailures > 0) {
			searchFailures--
			throw NetworkError(ErrorReason.NoConnection)
		}
		val next = statusResponses.removeFirstOrNull() ?: latest!!
		latest = next
		return next
	}
}

fun completedAnalysis(situation: String, task: String, action: String, result: String) = Analysis(
	id = "a1",
	type = "STAR_IMPROVEMENT",
	status = AnalysisStatus.COMPLETED,
	result = JsonObject(
		mapOf(
			"situation" to JsonPrimitive(situation),
			"task" to JsonPrimitive(task),
			"action" to JsonPrimitive(action),
			"result" to JsonPrimitive(result),
		),
	),
)

fun analysisInProgress() = Analysis(id = "a1", type = "STAR_IMPROVEMENT", status = AnalysisStatus.PROCESSING)

fun failedAnalysis(message: String) =
	Analysis(id = "a1", type = "STAR_IMPROVEMENT", status = AnalysisStatus.ERROR, error = message)
