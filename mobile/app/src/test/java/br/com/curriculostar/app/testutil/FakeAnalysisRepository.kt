package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import br.com.curriculostar.app.data.analysis.dto.AtsAdjustment
import br.com.curriculostar.app.data.analysis.dto.AtsCriteria
import br.com.curriculostar.app.data.analysis.dto.AtsExtraction
import br.com.curriculostar.app.data.analysis.dto.AtsResult
import br.com.curriculostar.app.data.analysis.dto.AtsScores
import br.com.curriculostar.app.data.analysis.dto.ExperienceComment
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

class FakeAnalysisRepository : AnalysisRepository {

	val requests = mutableListOf<Pair<String, String>>()
	val scoreRequests = mutableListOf<String>()
	var latestCompleted: Analysis? = null
	var latestFetchFailure: NetworkError? = null
	var statusResponses: ArrayDeque<Analysis> = ArrayDeque()
	var requestFailure: NetworkError? = null
	var searchFailures = 0
	private var latest: Analysis? = null

	override suspend fun requestImprovement(resumeId: String, experienceId: String): Analysis {
		requestFailure?.let { throw it }
		requests += resumeId to experienceId
		return Analysis(id = "a1", type = "STAR_IMPROVEMENT", status = AnalysisStatus.PENDING).also { latest = it }
	}

	override suspend fun requestScore(resumeId: String): Analysis {
		requestFailure?.let { throw it }
		scoreRequests += resumeId
		return Analysis(id = "n1", type = "RESUME_SCORE", status = AnalysisStatus.PENDING).also { latest = it }
	}

	override suspend fun latestScore(resumeId: String): Analysis? {
		latestFetchFailure?.let { throw it }
		return latestCompleted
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

	val compatibilityRequests = mutableListOf<Pair<String, String>>()
	val completedCompatibilities = mutableMapOf<Pair<String, String>, Analysis>()
	val scores = mutableMapOf<String, MutableMap<String, Int>>()
	val scoreQueries = mutableListOf<Pair<String, List<String>>>()

	override suspend fun requestCompatibility(resumeId: String, jobId: String): Analysis {
		requestFailure?.let { throw it }
		compatibilityRequests += resumeId to jobId
		return Analysis(id = "c1", type = "COMPATIBILITY", status = AnalysisStatus.PENDING).also { latest = it }
	}

	override suspend fun latestCompatibility(resumeId: String, jobId: String): Analysis? {
		latestFetchFailure?.let { throw it }
		return completedCompatibilities[resumeId to jobId]
	}

	override suspend fun compatibilityScores(resumeId: String, jobIds: List<String>): Map<String, Int> {
		scoreQueries += resumeId to jobIds
		return scores[resumeId].orEmpty().filterKeys { it in jobIds }
	}
}

fun completedCompatibility(score: Int) = Analysis(
	id = "c1",
	type = "COMPATIBILITY",
	status = AnalysisStatus.COMPLETED,
	result = buildJsonObject {
		put("score", score)
		putJsonArray("strengths") { add("Mesma área") }
		putJsonArray("gaps") { add("Falta React") }
	},
)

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

fun atsResult(finalScore: Int = 65) = AtsResult(
	scores = AtsScores(ats = 50, completeness = 100, finalScore = finalScore),
	criteria = AtsCriteria(starClarity = 20, measurableResults = 10, keywords = 15, objectiveCoherence = 5),
	extracted = AtsExtraction(targetRole = "Estagiária de TI", skills = listOf("Kotlin", "SQL"), experienceDuration = "6 meses"),
	strengths = listOf("Ação clara"),
	alerts = listOf("Nenhum resultado com número"),
	adjustments = listOf(AtsAdjustment(target = "Objetivo", text = "Cite a área.")),
	byExperience = listOf(ExperienceComment(experienceId = "e1", title = "Estagiária — Loja X", comment = "Falta o efeito.")),
)

fun completedScore(result: AtsResult = atsResult()) = Analysis(
	id = "n1",
	type = "RESUME_SCORE",
	status = AnalysisStatus.COMPLETED,
	result = Json.encodeToJsonElement(AtsResult.serializer(), result),
)

fun scoreInProgress() = Analysis(id = "n1", type = "RESUME_SCORE", status = AnalysisStatus.PROCESSING)

fun failedScore(message: String) =
	Analysis(id = "n1", type = "RESUME_SCORE", status = AnalysisStatus.ERROR, error = message)
