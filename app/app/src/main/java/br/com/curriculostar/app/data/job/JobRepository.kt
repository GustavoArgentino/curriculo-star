package br.com.curriculostar.app.data.job

import br.com.curriculostar.app.data.remoteCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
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
	val saved: Boolean = false,
)

@Serializable
data class JobSearch(val jobs: List<JobPosting>, val outdated: Boolean)

data class SavedJobChanged(val id: String, val saved: Boolean)

interface JobRepository {
	suspend fun search(keyword: String, city: String): JobSearch
	suspend fun detail(id: String): JobPosting
	suspend fun saved(): List<JobPosting>
	suspend fun save(id: String)
	suspend fun removeSaved(id: String)
	val savedJobsChanged: SharedFlow<SavedJobChanged>
}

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

class RemoteJobRepository(private val api: JobApi, private val json: Json) : JobRepository {

	private val _savedJobsChanged = MutableSharedFlow<SavedJobChanged>(extraBufferCapacity = 16)
	override val savedJobsChanged: SharedFlow<SavedJobChanged> = _savedJobsChanged.asSharedFlow()

	override suspend fun search(keyword: String, city: String) =
		remoteCall(json) { api.search(keyword.trim(), city.trim()) }

	override suspend fun detail(id: String) = remoteCall(json) { api.detail(id) }

	override suspend fun saved() = remoteCall(json) { api.saved() }

	override suspend fun save(id: String) {
		remoteCall(json) { api.save(id) }
		_savedJobsChanged.emit(SavedJobChanged(id, saved = true))
	}

	override suspend fun removeSaved(id: String) {
		remoteCall(json) { api.removeSaved(id) }
		_savedJobsChanged.emit(SavedJobChanged(id, saved = false))
	}
}
