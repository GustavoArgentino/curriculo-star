package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.job.JobRepository
import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.data.job.dto.JobSearch
import br.com.curriculostar.app.data.preferences.PreferencesStore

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
	summary = "Vaga para estudante de TI.",
	url = "https://www.adzuna.com.br/land/ad/$id",
)
