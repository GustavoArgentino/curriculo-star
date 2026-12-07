package br.com.curriculostar.app.data.resume

import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import kotlinx.serialization.json.Json
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface ResumeRepository {
	suspend fun list(): List<ResumeSummary>
	suspend fun delete(id: String)
}

interface ResumeApi {
	@GET("resumes")
	suspend fun list(): List<ResumeSummary>

	@DELETE("resumes/{id}")
	suspend fun delete(@Path("id") id: String)
}

class RemoteResumeRepository(private val api: ResumeApi, private val json: Json) : ResumeRepository {
	override suspend fun list() = remoteCall(json) { api.list() }
	override suspend fun delete(id: String) = remoteCall(json) { api.delete(id) }
}
