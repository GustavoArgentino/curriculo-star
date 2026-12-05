package br.com.curriculostar.app.data.session

import kotlinx.coroutines.flow.StateFlow

const val SESSION_EXPIRED = "Sua sessão expirou. Entre novamente."

data class Session(val accessToken: String, val expiresAtEpochSeconds: Long) {
	fun valid(nowEpochSeconds: Long): Boolean = expiresAtEpochSeconds > nowEpochSeconds
}

sealed interface SessionState {
	data object Checking : SessionState
	data class LoggedOut(val reason: String? = null) : SessionState
	data class LoggedIn(val session: Session) : SessionState
}

interface SessionStore {
	val state: StateFlow<SessionState>
	suspend fun save(session: Session)
	suspend fun signOut()
	suspend fun expire(tokenRejected: String)
}
