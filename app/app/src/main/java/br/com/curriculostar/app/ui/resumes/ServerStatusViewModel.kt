package br.com.curriculostar.app.ui.resumes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import br.com.curriculostar.app.data.status.ServerStatus
import br.com.curriculostar.app.data.status.StatusRepository
import br.com.curriculostar.app.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ServerStatusViewModel(private val repository: StatusRepository) : ViewModel() {

	private val _state = MutableStateFlow<UiState<ServerStatus>>(UiState.Loading)
	val state: StateFlow<UiState<ServerStatus>> = _state.asStateFlow()

	init {
		load()
	}

	fun load() {
		_state.value = UiState.Loading
		viewModelScope.launch {
			_state.value = try {
				UiState.Success(repository.query())
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				UiState.Error(e.message ?: UNEXPECTED_ERROR)
			}
		}
	}
}
