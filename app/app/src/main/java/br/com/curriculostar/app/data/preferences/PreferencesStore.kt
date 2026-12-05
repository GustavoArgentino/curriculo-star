package br.com.curriculostar.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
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
		context.preferencesDataStore.data
			.catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
			.map { it[resumeKey] }
			.first()

	override suspend fun selectResume(id: String) {
		try {
			context.preferencesDataStore.edit { it[resumeKey] = id }
		} catch (e: IOException) {
		}
	}
}
