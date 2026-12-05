package br.com.curriculostar.app.ui.resumes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.profile.ProfileRepository
import br.com.curriculostar.app.data.profile.dto.Profile
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MyProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

	private val _state = MutableStateFlow<UiState<Profile>>(UiState.Loading)
	val state: StateFlow<UiState<Profile>> = _state.asStateFlow()

	private var loadJob: Job? = null

	init {
		load()
	}

	fun load() {
		loadJob?.cancel()
		_state.value = UiState.Loading
		loadJob = viewModelScope.launch {
			_state.value = try {
				UiState.Success(repository.myProfile())
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				UiState.Error(e.toUiText())
			}
		}
	}
}
