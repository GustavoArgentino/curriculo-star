package br.com.curriculostar.app.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.awaitCompletion
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import br.com.curriculostar.app.data.analysis.dto.AtsResult
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.serverErrorText
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

sealed interface AtsAnalysisUiState {
	data object Opening : AtsAnalysisUiState
	data object NoAnalysis : AtsAnalysisUiState
	data object Analyzing : AtsAnalysisUiState
	data class Ready(val result: AtsResult) : AtsAnalysisUiState
	data class Failed(val message: UiText, val onOpen: Boolean = false) : AtsAnalysisUiState
}

private val json = Json { ignoreUnknownKeys = true }

class AtsAnalysisViewModel(
	private val analyses: AnalysisRepository,
	private val resumeId: String,
) : ViewModel() {

	private val _state = MutableStateFlow<AtsAnalysisUiState>(AtsAnalysisUiState.Opening)
	val state: StateFlow<AtsAnalysisUiState> = _state.asStateFlow()

	init {
		open()
	}

	fun retry() {
		val current = _state.value
		if (current is AtsAnalysisUiState.Failed && current.onOpen) open() else analyze()
	}

	fun analyze() {
		if (_state.value == AtsAnalysisUiState.Analyzing || _state.value == AtsAnalysisUiState.Opening) return
		_state.value = AtsAnalysisUiState.Analyzing
		viewModelScope.launch {
			runWithError(onFail = ::fail) {
				val completed = analyses.awaitCompletion(analyses.requestScore(resumeId))
				_state.value = completed?.let(::stateOf) ?: AtsAnalysisUiState.Failed(ErrorReason.AiTimedOut.toUiText())
			}
		}
	}

	private fun open() {
		_state.value = AtsAnalysisUiState.Opening
		viewModelScope.launch {
			runWithError(onFail = { _state.value = AtsAnalysisUiState.Failed(it.toUiText(), onOpen = true) }) {
				_state.value = analyses.latestScore(resumeId)?.let(::stateOf) ?: AtsAnalysisUiState.NoAnalysis
			}
		}
	}

	private fun fail(error: Throwable) {
		_state.value = AtsAnalysisUiState.Failed(error.toUiText())
	}

	private fun stateOf(analysis: Analysis): AtsAnalysisUiState = when (analysis.status) {
		AnalysisStatus.ERROR -> AtsAnalysisUiState.Failed(serverErrorText(analysis.error))
		else -> analysis.result
			?.let { runCatching { json.decodeFromJsonElement(AtsResult.serializer(), it) }.getOrNull() }
			?.let { AtsAnalysisUiState.Ready(it) }
			?: AtsAnalysisUiState.Failed(ErrorReason.AiBadFormat.toUiText())
	}
}
