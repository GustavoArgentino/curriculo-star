package br.com.curriculostar.app.data.auth

import br.com.curriculostar.app.data.auth.dto.LoginGoogleRequest
import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.session.Session
import br.com.curriculostar.app.data.session.SessionStore
import java.time.Instant
import kotlinx.serialization.json.Json

interface AuthRepository {
	suspend fun signInWithGoogle(idToken: String)
}

class RemoteAuthRepository(
	private val api: AuthApi,
	private val sessionStore: SessionStore,
	private val json: Json,
) : AuthRepository {

	override suspend fun signInWithGoogle(idToken: String) {
		val response = remoteCall(json) { api.signInWithGoogle(LoginGoogleRequest(idToken)) }
		sessionStore.save(Session(response.accessToken, Instant.parse(response.expiresAt).epochSecond))
	}
}
