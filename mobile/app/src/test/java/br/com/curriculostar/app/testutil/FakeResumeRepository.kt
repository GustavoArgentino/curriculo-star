package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeData
import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.data.resume.dto.ResumeSummary

class FakeResumeRepository : ResumeRepository {

	val resumes = linkedMapOf<String, ResumeData>()
	var failure: ErrorReason? = null
	var errorWithFields: NetworkError? = null
	var nextId = 1

	private fun failIfNeeded() {
		errorWithFields?.let { throw it }
		failure?.let { throw NetworkError(it) }
	}

	override suspend fun list(): List<ResumeSummary> {
		failIfNeeded()
		return resumes.map { (id, data) -> ResumeSummary(id, data.title, "2026-12-01T12:00:00Z") }
	}

	override suspend fun search(id: String): ResumeDetail {
		failIfNeeded()
		val data = resumes[id] ?: throw NetworkError(ErrorReason.Server("O recurso não foi encontrado."), status = 404)
		return ResumeDetail(id, data, "2026-12-01T12:00:00Z")
	}

	override suspend fun create(data: ResumeData): ResumeDetail {
		failIfNeeded()
		val id = "new${nextId++}"
		resumes[id] = data
		return ResumeDetail(id, data, "2026-12-01T12:00:00Z")
	}

	override suspend fun update(id: String, data: ResumeData): ResumeDetail {
		failIfNeeded()
		resumes[id] = data
		return ResumeDetail(id, data, "2026-12-01T12:00:00Z")
	}

	override suspend fun duplicate(id: String): ResumeDetail {
		failIfNeeded()
		val original = resumes[id] ?: throw NetworkError(ErrorReason.Server("O recurso não foi encontrado."), status = 404)
		return create(original.copy(title = "${original.title} (cópia)"))
	}

	override suspend fun delete(id: String) {
		failIfNeeded()
		resumes.remove(id)
	}
}

fun sampleData(title: String = "Estágio em TI") = ResumeData(
	title = title,
	fullName = "Ana Souza",
	city = "Hortolândia",
	email = "ana@exemplo.com",
	phone = null,
	linkedin = null,
	objective = null,
	education = null,
	skills = listOf("Kotlin"),
)
