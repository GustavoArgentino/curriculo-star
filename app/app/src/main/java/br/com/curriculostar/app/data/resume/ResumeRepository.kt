package br.com.curriculostar.app.data.resume

import br.com.curriculostar.app.data.remoteCall
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

@Serializable
data class ResumeData(
	val title: String,
	val fullName: String,
	val city: String?,
	val email: String,
	val phone: String?,
	val linkedin: String?,
	val objective: String?,
	val education: String?,
	val skills: List<String>,
)

@Serializable
data class ResumeSummary(val id: String, val title: String, val updatedAt: String)

@Serializable
data class ResumeDetail(val id: String, val data: ResumeData, val updatedAt: String)

interface ResumeRepository {
	suspend fun list(): List<ResumeSummary>
	suspend fun search(id: String): ResumeDetail
	suspend fun create(data: ResumeData): ResumeDetail
	suspend fun update(id: String, data: ResumeData): ResumeDetail
	suspend fun duplicate(id: String): ResumeDetail
	suspend fun delete(id: String)
}

interface ResumeApi {
	@GET("resumes")
	suspend fun list(): List<ResumeSummary>

	@GET("resumes/{id}")
	suspend fun search(@Path("id") id: String): ResumeDetail

	@POST("resumes")
	suspend fun create(@Body data: ResumeData): ResumeDetail

	@PUT("resumes/{id}")
	suspend fun update(@Path("id") id: String, @Body data: ResumeData): ResumeDetail

	@POST("resumes/{id}/duplicate")
	suspend fun duplicate(@Path("id") id: String): ResumeDetail

	@DELETE("resumes/{id}")
	suspend fun delete(@Path("id") id: String)
}

class RemoteResumeRepository(private val api: ResumeApi, private val json: Json) : ResumeRepository {
	override suspend fun list() = remoteCall(json) { api.list() }
	override suspend fun search(id: String) = remoteCall(json) { api.search(id) }
	override suspend fun create(data: ResumeData) = remoteCall(json) { api.create(data) }
	override suspend fun update(id: String, data: ResumeData) = remoteCall(json) { api.update(id, data) }
	override suspend fun duplicate(id: String) = remoteCall(json) { api.duplicate(id) }
	override suspend fun delete(id: String) = remoteCall(json) { api.delete(id) }
}
