package br.com.curriculostar.app.data.resume

import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.data.resume.dto.ResumeRequest
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import kotlinx.serialization.json.Json
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ResumeRepository {
	suspend fun list(): List<ResumeSummary>
	suspend fun search(id: String): ResumeDetail
	suspend fun create(request: ResumeRequest): ResumeDetail
	suspend fun update(id: String, request: ResumeRequest): ResumeDetail
	suspend fun duplicate(id: String): ResumeDetail
	suspend fun delete(id: String)
}

interface ResumeApi {
	@GET("resumes")
	suspend fun list(): List<ResumeSummary>

	@GET("resumes/{id}")
	suspend fun search(@Path("id") id: String): ResumeDetail

	@POST("resumes")
	suspend fun create(@Body request: ResumeRequest): ResumeDetail

	@PUT("resumes/{id}")
	suspend fun update(@Path("id") id: String, @Body request: ResumeRequest): ResumeDetail

	@POST("resumes/{id}/duplicate")
	suspend fun duplicate(@Path("id") id: String): ResumeDetail

	@DELETE("resumes/{id}")
	suspend fun delete(@Path("id") id: String)
}

class RemoteResumeRepository(private val api: ResumeApi, private val json: Json) : ResumeRepository {
	override suspend fun list() = remoteCall(json) { api.list() }
	override suspend fun search(id: String) = remoteCall(json) { api.search(id) }
	override suspend fun create(request: ResumeRequest) = remoteCall(json) { api.create(request) }
	override suspend fun update(id: String, request: ResumeRequest) = remoteCall(json) { api.update(id, request) }
	override suspend fun duplicate(id: String) = remoteCall(json) { api.duplicate(id) }
	override suspend fun delete(id: String) = remoteCall(json) { api.delete(id) }
}
