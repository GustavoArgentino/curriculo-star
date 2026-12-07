package br.com.curriculostar.app.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private val Context.sessionDataStore by preferencesDataStore(name = "session")

class DataStoreSessionStore(private val context: Context, scope: CoroutineScope) : SessionStore {

	private val tokenKey = stringPreferencesKey("access_token")
	private val expiresAtKey = longPreferencesKey("expires_at")
	private val lastLogoutReason = MutableStateFlow<LogoutReason?>(null)

	override val state: StateFlow<SessionState> =
		combine(context.sessionDataStore.data, lastLogoutReason) { preferences, reason ->
			val token = preferences[tokenKey]
			val expiresAt = preferences[expiresAtKey]
			when {
				token == null || expiresAt == null -> SessionState.LoggedOut(reason)
				Session(token, expiresAt).valid(System.currentTimeMillis() / 1000) ->
					SessionState.LoggedIn(Session(token, expiresAt))
				else -> SessionState.LoggedOut(LogoutReason.Expired)
			}
		}.stateIn(scope, SharingStarted.Eagerly, SessionState.Checking)

	override suspend fun save(session: Session) {
		lastLogoutReason.value = null
		context.sessionDataStore.edit {
			it[tokenKey] = session.accessToken
			it[expiresAtKey] = session.expiresAtEpochSeconds
		}
	}

	override suspend fun signOut() {
		lastLogoutReason.value = null
		context.sessionDataStore.edit { it.clear() }
	}

	override suspend fun expire(tokenRejected: String) {
		context.sessionDataStore.edit {
			if (it[tokenKey] == tokenRejected) {
				lastLogoutReason.value = LogoutReason.Expired
				it.clear()
			}
		}
	}
}
