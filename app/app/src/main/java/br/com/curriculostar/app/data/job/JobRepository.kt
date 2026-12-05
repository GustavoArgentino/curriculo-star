package br.com.curriculostar.app.data.job

import br.com.curriculostar.app.data.remoteCall
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class JobPosting(
	val id: String,
	val title: String,
	val company: String? = null,
	val city: String? = null,
	val minSalary: Double? = null,
	val maxSalary: Double? = null,
	val summary: String? = null,
	val url: String,
	val publishedAt: String? = null,
)

@Serializable
data class JobSearch(val jobs: List<JobPosting>, val outdated: Boolean)

interface JobRepository {
	suspend fun search(keyword: String, city: String): JobSearch
	suspend fun detail(id: String): JobPosting
}

interface JobApi {
	@GET("jobs")
	suspend fun search(@Query("keyword") keyword: String, @Query("city") city: String): JobSearch

	@GET("jobs/{id}")
	suspend fun detail(@Path("id") id: String): JobPosting
}

class RemoteJobRepository(private val api: JobApi, private val json: Json) : JobRepository {
	override suspend fun search(keyword: String, city: String) =
		remoteCall(json) { api.search(keyword.trim(), city.trim()) }

	override suspend fun detail(id: String) = remoteCall(json) { api.detail(id) }
}
