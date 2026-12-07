package br.com.curriculostar.app.data.experience

import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.remoteCall
import kotlinx.serialization.json.Json
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface ExperienceRepository {
	suspend fun list(resumeId: String): List<Experience>
	suspend fun delete(resumeId: String, id: String)
}

interface ExperienceApi {
	@GET("resumes/{resumeId}/experiences")
	suspend fun list(@Path("resumeId") resumeId: String): List<Experience>

	@DELETE("resumes/{resumeId}/experiences/{id}")
	suspend fun delete(@Path("resumeId") resumeId: String, @Path("id") id: String)
}

class RemoteExperienceRepository(private val api: ExperienceApi, private val json: Json) : ExperienceRepository {
	override suspend fun list(resumeId: String) = remoteCall(json) { api.list(resumeId) }
	override suspend fun delete(resumeId: String, id: String) = remoteCall(json) { api.delete(resumeId, id) }
}
