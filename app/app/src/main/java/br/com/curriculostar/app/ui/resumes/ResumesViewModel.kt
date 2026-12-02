package br.com.curriculostar.app.ui.resumes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.ResumeSummary
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.asUiState
import br.com.curriculostar.app.ui.common.runWithError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ResumesViewModel(private val repository: ResumeRepository) : ViewModel() {

	private val _state = MutableStateFlow<UiState<List<ResumeSummary>>>(UiState.Loading)
	val state: StateFlow<UiState<List<ResumeSummary>>> = _state.asStateFlow()

	private val _notice = MutableStateFlow<String?>(null)
	val notice: StateFlow<String?> = _notice.asStateFlow()

	private val _duplicating = MutableStateFlow<String?>(null)
	val duplicating: StateFlow<String?> = _duplicating.asStateFlow()

	fun load() {
		if (_state.value !is UiState.Success) _state.value = UiState.Loading
		viewModelScope.launch { _state.value = fetchList() }
	}

	fun delete(id: String) {
		viewModelScope.launch {
			runWithError(onFail = { _notice.value = it.message ?: UNEXPECTED_ERROR }) {
				repository.delete(id)
				_state.value = fetchList()
			}
		}
	}

	fun duplicate(id: String) {
		if (_duplicating.value != null) return
		_duplicating.value = id
		viewModelScope.launch {
			try {
				runWithError(onFail = { _notice.value = it.message ?: UNEXPECTED_ERROR }) {
					repository.duplicate(id)
					_state.value = fetchList()
				}
			} finally {
				_duplicating.value = null
			}
		}
	}

	fun noticeShown() {
		_notice.value = null
	}

	private suspend fun fetchList(): UiState<List<ResumeSummary>> =
		when (val result = asUiState { repository.list() }) {
			is UiState.Success -> if (result.data.isEmpty()) UiState.Empty else result
			else -> result
		}
}
