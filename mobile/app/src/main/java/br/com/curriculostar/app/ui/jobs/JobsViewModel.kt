package br.com.curriculostar.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.analysis.AnalysisRepository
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

enum class JobFilter(val label: String) {
	Search("Buscar vagas"),
	Saved("Salvas"),
}

data class JobsUiState(
	val resumes: List<ResumeSummary> = emptyList(),
	val selectedResume: String? = null,
	val keyword: String = "",
	val city: String = "",
	val search: SearchUiState = SearchUiState.Idle,
	val filter: JobFilter = JobFilter.Search,
	val saved: SearchUiState = SearchUiState.Idle,
	val scores: Map<String, Int> = emptyMap(),
)

class JobsViewModel(
	private val resumes: ResumeRepository,
	private val jobs: JobRepository,
	private val preferences: PreferencesStore,
	private val analyses: AnalysisRepository,
) : ViewModel() {

	private val _state = MutableStateFlow(JobsUiState())
	val state: StateFlow<JobsUiState> = _state.asStateFlow()

	private var currentSearch: Job? = null
	private var currentPrefill: Job? = null
	private var currentSaved: Job? = null
	private var currentScores: Job? = null

	init {
		viewModelScope.launch {
			jobs.savedJobsChanged.collect { changed ->
				_state.update { it.copy(search = it.search.withSaved(changed.id, changed.saved)) }
				if (_state.value.filter == JobFilter.Saved) loadSaved(showLoading = false)
			}
		}
		currentPrefill = viewModelScope.launch {
			var list = emptyList<ResumeSummary>()
			runWithError(onFail = {}) { list = resumes.list() }
			val remembered = preferences.selectedResume()
			val chosen = list.firstOrNull { it.id == remembered } ?: list.firstOrNull()
			_state.update { it.copy(resumes = list) }
			if (chosen != null) {
				if (chosen.id != remembered) preferences.selectResume(chosen.id)
				prefill(chosen.id, keepWhatWasTyped = true)
				updateScores()
			}
		}
	}

	fun selectResume(id: String) {
		if (id == _state.value.selectedResume) return
		currentPrefill?.cancel()
		_state.update { it.copy(scores = emptyMap()) }
		currentPrefill = viewModelScope.launch {
			preferences.selectResume(id)
			prefill(id, keepWhatWasTyped = false)
			updateScores()
		}
	}

	fun show(filter: JobFilter) {
		_state.update { it.copy(filter = filter) }
		if (filter == JobFilter.Saved) loadSaved()
	}

	fun loadSaved() = loadSaved(showLoading = true)

	private fun loadSaved(showLoading: Boolean) {
		currentSaved?.cancel()
		if (showLoading) _state.update { it.copy(saved = SearchUiState.Searching) }
		currentSaved = viewModelScope.launch {
			runWithError(onFail = { error ->
				_state.update { it.copy(saved = SearchUiState.Error(error.toUiText())) }
			}) {
				val list = jobs.saved()
				val saved = if (list.isEmpty()) SearchUiState.Empty else SearchUiState.Result(list, outdated = false)
				_state.update { it.copy(saved = saved) }
				updateScores()
			}
		}
	}

	fun updateScores() {
		val current = _state.value
		val resumeId = current.selectedResume ?: return
		val ids = (current.search.shownJobs() + current.saved.shownJobs()).map { it.id }.distinct()
		if (ids.isEmpty()) return
		currentScores?.cancel()
		currentScores = viewModelScope.launch {
			runWithError(onFail = {}) {
				val scores = analyses.compatibilityScores(resumeId, ids)
				_state.update { if (it.selectedResume == resumeId) it.copy(scores = scores) else it }
			}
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
				updateScores()
			}
		}
	}

	private suspend fun prefill(id: String, keepWhatWasTyped: Boolean) {
		_state.update { it.copy(selectedResume = id) }
		runWithError(onFail = {}) {
			val data = resumes.search(id).data
			_state.update {
				if (keepWhatWasTyped && (it.keyword.isNotEmpty() || it.city.isNotEmpty())) it
				else it.copy(keyword = searchKeyword(data.title), city = data.city.orEmpty())
			}
		}
	}
}

private val INTERNSHIP_PREFIX = Regex("""^(est[aá]gio|vaga)\s+(em|de|na|no)\s+""", RegexOption.IGNORE_CASE)

internal fun searchKeyword(title: String): String = title.trim().replace(INTERNSHIP_PREFIX, "")

private fun SearchUiState.shownJobs(): List<JobPosting> =
	if (this is SearchUiState.Result) jobs else emptyList()

private fun SearchUiState.withSaved(id: String, saved: Boolean): SearchUiState =
	if (this is SearchUiState.Result) copy(jobs = jobs.map { if (it.id == id) it.copy(saved = saved) else it })
	else this
