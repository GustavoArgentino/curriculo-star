package br.com.curriculostar.app.data.auth

import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.session.Session
import br.com.curriculostar.app.data.session.SessionStore
import java.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthRepository {
	suspend fun signInWithGoogle(idToken: String)
}

@Serializable
data class GoogleLoginRequest(@SerialName("id_token") val idToken: String)

@Serializable
data class LoginResponse(
	@SerialName("access_token") val accessToken: String,
	@SerialName("expires_at") val expiresAt: String,
)

interface AuthApi {
	@POST("auth/google")
	suspend fun signInWithGoogle(@Body request: GoogleLoginRequest): LoginResponse
}

class RemoteAuthRepository(
	private val api: AuthApi,
	private val sessionStore: SessionStore,
	private val json: Json,
) : AuthRepository {

	override suspend fun signInWithGoogle(idToken: String) {
		val response = remoteCall(json) { api.signInWithGoogle(GoogleLoginRequest(idToken)) }
		sessionStore.save(Session(response.accessToken, Instant.parse(response.expiresAt).epochSecond))
	}
}
