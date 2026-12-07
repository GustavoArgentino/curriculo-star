package br.com.curriculostar.app.ui.experience

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.asUiState
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExperiencesViewModel(
	private val repository: ExperienceRepository,
	private val resumeId: String,
) : ViewModel() {

	private val _state = MutableStateFlow<UiState<List<Experience>>>(UiState.Loading)
	val state: StateFlow<UiState<List<Experience>>> = _state.asStateFlow()

	private val _notice = MutableStateFlow<UiText?>(null)
	val notice: StateFlow<UiText?> = _notice.asStateFlow()

	private var loadJob: Job? = null

	fun load() {
		loadJob?.cancel()
		_notice.value = null
		if (_state.value !is UiState.Success) _state.value = UiState.Loading
		loadJob = viewModelScope.launch { _state.value = fetchList() }
	}

	fun delete(id: String) {
		viewModelScope.launch {
			_notice.value = null
			runWithError(onFail = { _notice.value = it.toUiText() }) {
				repository.delete(resumeId, id)
				_state.value = fetchList()
			}
		}
	}

	fun noticeShown() {
		_notice.value = null
	}

	private suspend fun fetchList(): UiState<List<Experience>> =
		when (val result = asUiState { repository.list(resumeId) }) {
			is UiState.Success -> if (result.data.isEmpty()) UiState.Empty else result
			else -> result
		}
}
