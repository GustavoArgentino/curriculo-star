package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.experience.dto.ExperienceType

class FakeExperienceRepository : ExperienceRepository {

	val experiences = linkedMapOf<String, Pair<String, ExperienceData>>()
	var failure: NetworkError? = null
	private var nextId = 1

	private fun failIfNeeded() {
		failure?.let { throw it }
	}

	override suspend fun list(resumeId: String): List<Experience> {
		failIfNeeded()
		return experiences.filterValues { it.first == resumeId }.map { (id, par) -> Experience(id, par.second) }
	}

	override suspend fun search(resumeId: String, id: String): Experience {
		failIfNeeded()
		val par = experiences[id]?.takeIf { it.first == resumeId }
			?: throw NetworkError(ErrorReason.Server("O recurso não foi encontrado."), status = 404)
		return Experience(id, par.second)
	}

	override suspend fun create(resumeId: String, data: ExperienceData): Experience {
		failIfNeeded()
		val id = "e${nextId++}"
		experiences[id] = resumeId to data
		return Experience(id, data)
	}

	override suspend fun update(resumeId: String, id: String, data: ExperienceData): Experience {
		failIfNeeded()
		experiences[id] = resumeId to data
		return Experience(id, data)
	}

	override suspend fun delete(resumeId: String, id: String) {
		failIfNeeded()
		experiences.remove(id)
	}
}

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
