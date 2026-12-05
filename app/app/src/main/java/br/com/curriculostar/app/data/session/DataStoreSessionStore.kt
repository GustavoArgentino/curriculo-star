package br.com.curriculostar.app.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private val Context.sessionDataStore by preferencesDataStore(name = "session")

class DataStoreSessionStore(
	private val context: Context,
	scope: CoroutineScope,
	private val nowEpochSeconds: () -> Long = { System.currentTimeMillis() / 1000 },
) : SessionStore {

	private val tokenKey = stringPreferencesKey("access_token")
	private val expiresAtKey = longPreferencesKey("expires_at")

	override val state: StateFlow<SessionState> = context.sessionDataStore.data
		.map { preferences ->
			val token = preferences[tokenKey]
			val expiresAt = preferences[expiresAtKey]
			val session = if (token != null && expiresAt != null) Session(token, expiresAt) else null
			if (session != null && session.valid(nowEpochSeconds())) SessionState.LoggedIn(session) else SessionState.LoggedOut
		}
		.stateIn(scope, SharingStarted.Eagerly, SessionState.Checking)

	override suspend fun save(session: Session) {
		context.sessionDataStore.edit {
			it[tokenKey] = session.accessToken
			it[expiresAtKey] = session.expiresAtEpochSeconds
		}
	}

	override suspend fun clear() {
		context.sessionDataStore.edit { it.clear() }
	}
}
