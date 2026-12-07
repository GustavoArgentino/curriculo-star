package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.experience.dto.ExperienceType

class FakeExperienceRepository : ExperienceRepository {

	val experiences = linkedMapOf<String, Pair<String, ExperienceData>>()
	var failure: NetworkError? = null

	private fun failIfNeeded() {
		failure?.let { throw it }
	}

	override suspend fun list(resumeId: String): List<Experience> {
		failIfNeeded()
		return experiences.filterValues { it.first == resumeId }.map { (id, par) -> Experience(id, par.second) }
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
