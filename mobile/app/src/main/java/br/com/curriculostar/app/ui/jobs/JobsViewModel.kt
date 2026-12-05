package br.com.curriculostar.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.job.JobRepository
import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.data.preferences.PreferencesStore
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SearchUiState {
	data object Idle : SearchUiState
	data object Searching : SearchUiState
	data class Result(val jobs: List<JobPosting>, val outdated: Boolean) : SearchUiState
	data object Empty : SearchUiState
	data class Error(val message: UiText) : SearchUiState
}

data class JobsUiState(
	val resumes: List<ResumeSummary> = emptyList(),
	val selectedResume: String? = null,
	val keyword: String = "",
	val city: String = "",
	val search: SearchUiState = SearchUiState.Idle,
)

class JobsViewModel(
	private val resumes: ResumeRepository,
	private val jobs: JobRepository,
	private val preferences: PreferencesStore,
) : ViewModel() {

	private val _state = MutableStateFlow(JobsUiState())
	val state: StateFlow<JobsUiState> = _state.asStateFlow()

	private var currentSearch: Job? = null
	private var currentPrefill: Job? = null

	init {
		currentPrefill = viewModelScope.launch {
			var list = emptyList<ResumeSummary>()
			runWithError(onFail = {}) { list = resumes.list() }
			val remembered = preferences.selectedResume()
			val chosen = list.firstOrNull { it.id == remembered } ?: list.firstOrNull()
			_state.update { it.copy(resumes = list) }
			if (chosen != null) {
				if (chosen.id != remembered) preferences.selectResume(chosen.id)
				prefill(chosen.id, keepWhatWasTyped = true)
			}
		}
	}

	fun selectResume(id: String) {
		if (id == _state.value.selectedResume) return
		currentPrefill?.cancel()
		currentPrefill = viewModelScope.launch {
			preferences.selectResume(id)
			prefill(id, keepWhatWasTyped = false)
		}
	}

	fun changeKeyword(text: String) = _state.update { it.copy(keyword = text) }

	fun changeCity(text: String) = _state.update { it.copy(city = text) }

	fun search() {
		val current = _state.value
		currentSearch?.cancel()
		_state.update { it.copy(search = SearchUiState.Searching) }
		currentSearch = viewModelScope.launch {
			runWithError(onFail = { error ->
				_state.update { it.copy(search = SearchUiState.Error(error.toUiText())) }
			}) {
				val result = jobs.search(current.keyword, current.city)
				val search = if (result.jobs.isEmpty()) SearchUiState.Empty
				else SearchUiState.Result(result.jobs, result.outdated)
				_state.update { it.copy(search = search) }
			}
		}
	}

	private suspend fun prefill(id: String, keepWhatWasTyped: Boolean) {
		_state.update { it.copy(selectedResume = id) }
		runWithError(onFail = {}) {
			val data = resumes.search(id).data
			_state.update {
				if (keepWhatWasTyped && (it.keyword.isNotEmpty() || it.city.isNotEmpty())) it
				else it.copy(keyword = data.title, city = data.city.orEmpty())
			}
		}
	}
}
