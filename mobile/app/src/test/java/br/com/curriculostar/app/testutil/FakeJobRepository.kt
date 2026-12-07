package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.job.JobRepository
import br.com.curriculostar.app.data.job.SavedJobChanged
import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.data.job.dto.JobSearch
import br.com.curriculostar.app.data.preferences.PreferencesStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class FakeJobRepository : JobRepository {

	val searches = mutableListOf<Pair<String, String>>()
	var response = JobSearch(jobs = listOf(sampleJob("v1")), outdated = false)
	var failure: NetworkError? = null
	val jobs = mutableMapOf<String, JobPosting>()

	override suspend fun search(keyword: String, city: String): JobSearch {
		failure?.let { throw it }
		searches += keyword to city
		return response
	}

	override suspend fun detail(id: String): JobPosting {
		failure?.let { throw it }
		return jobs[id] ?: throw NetworkError(ErrorReason.Server("O recurso não foi encontrado."), status = 404)
	}

	val savedIds = mutableListOf<String>()
	var saveFailure: NetworkError? = null
	var savedQueries = 0

	private val _savedJobsChanged = MutableSharedFlow<SavedJobChanged>(extraBufferCapacity = 16)
	override val savedJobsChanged: SharedFlow<SavedJobChanged> = _savedJobsChanged

	override suspend fun saved(): List<JobPosting> {
		failure?.let { throw it }
		savedQueries++
		return savedIds.map { (jobs[it] ?: sampleJob(it)).copy(saved = true) }
	}

	override suspend fun save(id: String) {
		saveFailure?.let { throw it }
		if (id !in savedIds) savedIds += id
		_savedJobsChanged.emit(SavedJobChanged(id, saved = true))
	}

	override suspend fun removeSaved(id: String) {
		saveFailure?.let { throw it }
		savedIds -= id
		_savedJobsChanged.emit(SavedJobChanged(id, saved = false))
	}
}

class FakePreferences(var selected: String? = null) : PreferencesStore {
	override suspend fun selectedResume() = selected

	override suspend fun selectResume(id: String) {
		selected = id
	}
}

fun sampleJob(id: String, title: String = "Estágio em TI") = JobPosting(
	id = id,
	title = title,
	company = "Empresa X",
	city = "Campinas, São Paulo",
	minSalary = 1500.0,
	maxSalary = 2000.0,
	description = "Vaga para estudante de TI.\n\nRequisitos: Kotlin e Git.",
	url = "https://www.adzuna.com.br/land/ad/$id",
)
