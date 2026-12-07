package br.com.curriculostar.app.data.job

import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.data.job.dto.JobSearch
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface JobApi {
	@GET("jobs")
	suspend fun search(@Query("keyword") keyword: String, @Query("city") city: String): JobSearch

	@GET("jobs/{id}")
	suspend fun detail(@Path("id") id: String): JobPosting

	@GET("jobs/saved")
	suspend fun saved(): List<JobPosting>

	@PUT("jobs/{id}/saved")
	suspend fun save(@Path("id") id: String)

	@DELETE("jobs/{id}/saved")
	suspend fun removeSaved(@Path("id") id: String)
}
