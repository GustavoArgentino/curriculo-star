package br.com.curriculostar.app.data.profile

import br.com.curriculostar.app.data.remoteCall
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.http.GET

@Serializable
data class Profile(val name: String, val email: String)

interface ProfileRepository {
	suspend fun myProfile(): Profile
}

interface ProfileApi {
	@GET("profiles/me")
	suspend fun myProfile(): Profile
}

class RemoteProfileRepository(private val api: ProfileApi, private val json: Json) : ProfileRepository {
	override suspend fun myProfile(): Profile = remoteCall(json) { api.myProfile() }
}
