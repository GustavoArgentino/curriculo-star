package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeData
import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.data.resume.dto.ResumeRequest
import br.com.curriculostar.app.data.resume.dto.ResumeSummary

class FakeResumeRepository : ResumeRepository {

	val resumes = linkedMapOf<String, ResumeData>()
	val experiences = mutableMapOf<String, List<Experience>>()
	var failure: ErrorReason? = null
	var errorWithFields: NetworkError? = null
	var nextId = 1
	private var nextExperienceId = 1

	private fun failIfNeeded() {
		errorWithFields?.let { throw it }
		failure?.let { throw NetworkError(it) }
	}

	private fun notFound() = NetworkError(ErrorReason.Server("O recurso não foi encontrado."), status = 404)

	private fun detail(id: String) =
		ResumeDetail(id, resumes.getValue(id), experiences[id].orEmpty(), "2026-12-01T12:00:00Z")

	override suspend fun list(): List<ResumeSummary> {
		failIfNeeded()
		return resumes.map { (id, data) -> ResumeSummary(id, data.title, "2026-12-01T12:00:00Z") }
	}

	override suspend fun search(id: String): ResumeDetail {
		failIfNeeded()
		if (id !in resumes) throw notFound()
		return detail(id)
	}

	override suspend fun create(request: ResumeRequest): ResumeDetail {
		failIfNeeded()
		val id = "new${nextId++}"
		return save(id, request)
	}

	override suspend fun update(id: String, request: ResumeRequest): ResumeDetail {
		failIfNeeded()
		if (id !in resumes) throw notFound()
		return save(id, request)
	}

	private fun save(id: String, request: ResumeRequest): ResumeDetail {
		val savedIds = experiences[id].orEmpty().map { it.id }.toSet()
		if (request.experiences.any { it.id != null && it.id !in savedIds }) throw notFound()
		resumes[id] = request.data
		experiences[id] = request.experiences.map { Experience(it.id ?: "e${nextExperienceId++}", it.data) }
		return detail(id)
	}

	override suspend fun duplicate(id: String): ResumeDetail {
		failIfNeeded()
		val original = resumes[id] ?: throw notFound()
		val copy = "new${nextId++}"
		resumes[copy] = original.copy(title = "${original.title} (cópia)")
		experiences[copy] = experiences[id].orEmpty().map { Experience("e${nextExperienceId++}", it.data) }
		return detail(copy)
	}

	override suspend fun delete(id: String) {
		failIfNeeded()
		resumes.remove(id)
		experiences.remove(id)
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

fun sampleExperience(organization: String = "IFSP") = ExperienceData(
	type = ExperienceType.ACADEMIC_PROJECT,
	organization = organization,
	role = "Desenvolvedor",
	startDate = "2025-02-01",
	endDate = null,
	situation = "A biblioteca do campus controlava empréstimos em papel.",
	task = null,
	action = null,
	result = null,
)
