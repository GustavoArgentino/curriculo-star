package br.com.curriculostar.app.data.job

import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.data.job.dto.JobSearch
import br.com.curriculostar.app.data.remoteCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.json.Json

data class SavedJobChanged(val id: String, val saved: Boolean)

interface JobRepository {
	suspend fun search(keyword: String, city: String): JobSearch
	suspend fun detail(id: String): JobPosting
	suspend fun saved(): List<JobPosting>
	suspend fun save(id: String)
	suspend fun removeSaved(id: String)
	val savedJobsChanged: SharedFlow<SavedJobChanged>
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
