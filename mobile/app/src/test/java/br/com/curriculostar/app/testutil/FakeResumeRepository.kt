package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeSummary

class FakeResumeRepository : ResumeRepository {

	val resumes = linkedMapOf<String, String>()
	var failure: ErrorReason? = null

	private fun failIfNeeded() {
		failure?.let { throw NetworkError(it) }
	}

	override suspend fun list(): List<ResumeSummary> {
		failIfNeeded()
		return resumes.map { (id, title) -> ResumeSummary(id, title, "2026-12-01T12:00:00Z") }
	}

	override suspend fun delete(id: String) {
		failIfNeeded()
		resumes.remove(id)
	}
}
