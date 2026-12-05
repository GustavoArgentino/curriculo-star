package br.com.curriculostar.app.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import br.com.curriculostar.app.data.analysis.AI_BAD_FORMAT
import br.com.curriculostar.app.data.analysis.AI_TIMED_OUT
import br.com.curriculostar.app.data.analysis.Analysis
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.AnalysisStatus
import br.com.curriculostar.app.data.analysis.AtsResult
import br.com.curriculostar.app.data.analysis.awaitCompletion
import br.com.curriculostar.app.ui.common.runWithError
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
	data class Failed(val message: String) : AtsAnalysisUiState
}

private val json = Json { ignoreUnknownKeys = true }

class AtsAnalysisViewModel(
	private val analyses: AnalysisRepository,
	private val resumeId: String,
) : ViewModel() {

	private val _state = MutableStateFlow<AtsAnalysisUiState>(AtsAnalysisUiState.Opening)
	val state: StateFlow<AtsAnalysisUiState> = _state.asStateFlow()

	init {
		viewModelScope.launch {
			runWithError(onFail = ::fail) {
				_state.value = analyses.latestScore(resumeId)?.let(::stateOf) ?: AtsAnalysisUiState.NoAnalysis
			}
		}
	}

	fun analyze() {
		if (_state.value == AtsAnalysisUiState.Analyzing) return
		_state.value = AtsAnalysisUiState.Analyzing
		viewModelScope.launch {
			runWithError(onFail = ::fail) {
				val completed = analyses.awaitCompletion(analyses.requestScore(resumeId))
				_state.value = completed?.let(::stateOf) ?: AtsAnalysisUiState.Failed(AI_TIMED_OUT)
			}
		}
	}

	private fun fail(error: Throwable) {
		_state.value = AtsAnalysisUiState.Failed(error.message ?: UNEXPECTED_ERROR)
	}

	private fun stateOf(analysis: Analysis): AtsAnalysisUiState = when (analysis.status) {
		AnalysisStatus.ERROR -> AtsAnalysisUiState.Failed(analysis.error ?: UNEXPECTED_ERROR)
		else -> analysis.result
			?.let { runCatching { json.decodeFromJsonElement(AtsResult.serializer(), it) }.getOrNull() }
			?.let { AtsAnalysisUiState.Ready(it) }
			?: AtsAnalysisUiState.Failed(AI_BAD_FORMAT)
	}
}
