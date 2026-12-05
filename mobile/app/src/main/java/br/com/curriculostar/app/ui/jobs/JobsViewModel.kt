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

	init {
		viewModelScope.launch {
			val list = runCatching { resumes.list() }.getOrDefault(emptyList())
			val remembered = preferences.selectedResume()
			val chosen = list.firstOrNull { it.id == remembered } ?: list.firstOrNull()
			_state.update { it.copy(resumes = list) }
			if (chosen != null) prefillAndSearch(chosen.id)
		}
	}

	fun selectResume(id: String) {
		if (id == _state.value.selectedResume) return
		viewModelScope.launch {
			preferences.selectResume(id)
			prefillAndSearch(id)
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

	private suspend fun prefillAndSearch(id: String) {
		_state.update { it.copy(selectedResume = id) }
		val data = runCatching { resumes.search(id).data }.getOrNull()
		if (data != null) {
			_state.update { it.copy(keyword = data.title, city = data.city.orEmpty()) }
		}
		search()
	}
}
