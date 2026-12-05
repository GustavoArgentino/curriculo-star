package br.com.curriculostar.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

interface PreferencesStore {
	suspend fun selectedResume(): String?
	suspend fun selectResume(id: String)
}

private val Context.preferencesDataStore by preferencesDataStore(name = "preferences")

class DataStorePreferencesStore(private val context: Context) : PreferencesStore {

	private val resumeKey = stringPreferencesKey("selected_resume")

	override suspend fun selectedResume(): String? =
		context.preferencesDataStore.data.map { it[resumeKey] }.first()

	override suspend fun selectResume(id: String) {
		context.preferencesDataStore.edit { it[resumeKey] = id }
	}
}
