package br.com.curriculostar.app.data.auth

import br.com.curriculostar.app.data.auth.dto.GoogleLoginRequest
import br.com.curriculostar.app.data.auth.dto.LoginResponse
import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.session.Session
import br.com.curriculostar.app.data.session.SessionStore
import java.time.Instant
import kotlinx.serialization.json.Json
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthRepository {
	suspend fun signInWithGoogle(idToken: String)
}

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
