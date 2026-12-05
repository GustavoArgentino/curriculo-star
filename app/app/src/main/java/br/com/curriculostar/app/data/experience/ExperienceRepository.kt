package br.com.curriculostar.app.data.experience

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
enum class ExperienceType(val label: String) {
	JOB("Emprego"),
	INTERNSHIP("Estágio"),
	ACADEMIC_PROJECT("Projeto acadêmico"),
	VOLUNTEERING("Voluntariado"),
	COURSE("Curso"),
}

@Serializable
data class ExperienceData(
	val type: ExperienceType,
	val organization: String,
	val role: String?,
	val startDate: String,
	val endDate: String?,
	val situation: String?,
	val task: String?,
	val action: String?,
	val result: String?,
)

@Serializable
data class Experience(val id: String, val data: ExperienceData)

interface ExperienceRepository {
	suspend fun list(resumeId: String): List<Experience>
	suspend fun search(resumeId: String, id: String): Experience
	suspend fun create(resumeId: String, data: ExperienceData): Experience
	suspend fun update(resumeId: String, id: String, data: ExperienceData): Experience
	suspend fun delete(resumeId: String, id: String)
}

interface ExperienceApi {
	@GET("resumes/{resumeId}/experiences")
	suspend fun list(@Path("resumeId") resumeId: String): List<Experience>

	@GET("resumes/{resumeId}/experiences/{id}")
	suspend fun search(@Path("resumeId") resumeId: String, @Path("id") id: String): Experience

	@POST("resumes/{resumeId}/experiences")
	suspend fun create(@Path("resumeId") resumeId: String, @Body data: ExperienceData): Experience

	@PUT("resumes/{resumeId}/experiences/{id}")
	suspend fun update(
		@Path("resumeId") resumeId: String,
		@Path("id") id: String,
		@Body data: ExperienceData,
	): Experience

	@DELETE("resumes/{resumeId}/experiences/{id}")
	suspend fun delete(@Path("resumeId") resumeId: String, @Path("id") id: String)
}

class RemoteExperienceRepository(private val api: ExperienceApi, private val json: Json) : ExperienceRepository {
	override suspend fun list(resumeId: String) = remoteCall(json) { api.list(resumeId) }
	override suspend fun search(resumeId: String, id: String) = remoteCall(json) { api.search(resumeId, id) }
	override suspend fun create(resumeId: String, data: ExperienceData) =
		remoteCall(json) { api.create(resumeId, data) }
	override suspend fun update(resumeId: String, id: String, data: ExperienceData) =
		remoteCall(json) { api.update(resumeId, id, data) }
	override suspend fun delete(resumeId: String, id: String) = remoteCall(json) { api.delete(resumeId, id) }
}
