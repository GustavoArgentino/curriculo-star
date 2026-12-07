package br.com.curriculostar.app.data.analysis

import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.CompatibilityScore
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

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
