package br.com.curriculostar.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.awaitCompletion
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import br.com.curriculostar.app.data.analysis.dto.CompatibilityResult
import br.com.curriculostar.app.data.preferences.PreferencesStore
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.serverErrorText
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

sealed interface CompatibilityUiState {
	data object Opening : CompatibilityUiState
	data object NoResume : CompatibilityUiState
	data class NoCalculation(val resume: ResumeSummary) : CompatibilityUiState
	data class Calculating(val resume: ResumeSummary) : CompatibilityUiState
	data class Ready(val resume: ResumeSummary, val result: CompatibilityResult) : CompatibilityUiState
	data class Failed(val resume: ResumeSummary?, val message: UiText) : CompatibilityUiState
}

private val json = Json { ignoreUnknownKeys = true }

class CompatibilityViewModel(
	private val analyses: AnalysisRepository,
	private val resumes: ResumeRepository,
	private val preferences: PreferencesStore,
	private val jobId: String,
) : ViewModel() {

	private val _state = MutableStateFlow<CompatibilityUiState>(CompatibilityUiState.Opening)
	val state: StateFlow<CompatibilityUiState> = _state.asStateFlow()

	private var resume: ResumeSummary? = null

	init {
		open()
	}

	fun retry() {
		val current = _state.value
		if (current is CompatibilityUiState.Failed && current.resume == null) open() else calculate()
	}

	fun calculate() {
		val chosen = resume ?: return
		if (_state.value is CompatibilityUiState.Calculating) return
		_state.value = CompatibilityUiState.Calculating(chosen)
		viewModelScope.launch {
			runWithError(onFail = { fail(chosen, it) }) {
				follow(chosen, analyses.requestCompatibility(chosen.id, jobId))
			}
		}
	}

	private suspend fun follow(chosen: ResumeSummary, analysis: Analysis) {
		_state.value = CompatibilityUiState.Calculating(chosen)
		val completed = analyses.awaitCompletion(analysis)
		_state.value = completed?.let { stateOf(chosen, it) } ?: CompatibilityUiState.Failed(chosen, ErrorReason.AiTimedOut.toUiText())
	}

	private fun open() {
		_state.value = CompatibilityUiState.Opening
		viewModelScope.launch {
			runWithError(onFail = { fail(null, it) }) {
				val list = resumes.list()
				val remembered = preferences.selectedResume()
				val chosen = list.firstOrNull { it.id == remembered } ?: list.firstOrNull()
				resume = chosen
				if (chosen == null) {
					_state.value = CompatibilityUiState.NoResume
					return@runWithError
				}
				val latest = analyses.latestCompatibility(chosen.id, jobId)
				when {
					latest == null -> _state.value = CompatibilityUiState.NoCalculation(chosen)
					latest.finished -> _state.value = stateOf(chosen, latest)
					else -> follow(chosen, latest)
				}
			}
		}
	}

	private fun fail(chosen: ResumeSummary?, error: Throwable) {
		_state.value = CompatibilityUiState.Failed(chosen, error.toUiText())
	}

	private fun stateOf(chosen: ResumeSummary, analysis: Analysis): CompatibilityUiState = when (analysis.status) {
		AnalysisStatus.ERROR -> CompatibilityUiState.Failed(chosen, serverErrorText(analysis.error))
		else -> analysis.result
			?.let { runCatching { json.decodeFromJsonElement(CompatibilityResult.serializer(), it) }.getOrNull() }
			?.let { CompatibilityUiState.Ready(chosen, it) }
			?: CompatibilityUiState.Failed(chosen, ErrorReason.AiBadFormat.toUiText())
	}
}
