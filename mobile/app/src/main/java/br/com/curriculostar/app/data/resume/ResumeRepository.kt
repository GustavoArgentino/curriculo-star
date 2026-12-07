package br.com.curriculostar.app.data.resume

import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.data.resume.dto.ResumeRequest
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import kotlinx.serialization.json.Json

interface ResumeRepository {
	suspend fun list(): List<ResumeSummary>
	suspend fun search(id: String): ResumeDetail
	suspend fun create(request: ResumeRequest): ResumeDetail
	suspend fun update(id: String, request: ResumeRequest): ResumeDetail
	suspend fun duplicate(id: String): ResumeDetail
	suspend fun delete(id: String)
}

class RemoteResumeRepository(private val api: ResumeApi, private val json: Json) : ResumeRepository {
	override suspend fun list() = remoteCall(json) { api.list() }
	override suspend fun search(id: String) = remoteCall(json) { api.search(id) }
	override suspend fun create(request: ResumeRequest) = remoteCall(json) { api.create(request) }
	override suspend fun update(id: String, request: ResumeRequest) = remoteCall(json) { api.update(id, request) }
	override suspend fun duplicate(id: String) = remoteCall(json) { api.duplicate(id) }
	override suspend fun delete(id: String) = remoteCall(json) { api.delete(id) }
}
