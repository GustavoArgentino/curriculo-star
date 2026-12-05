package br.com.curriculostar.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.auth.AuthRepository
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
	data object Idle : LoginUiState
	data object SigningIn : LoginUiState
	data class Error(val message: UiText) : LoginUiState
}

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

	private val _state = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
	val state: StateFlow<LoginUiState> = _state.asStateFlow()

	fun startedAccountChoice() {
		_state.value = LoginUiState.SigningIn
	}

	fun signInWithToken(idToken: String) {
		_state.value = LoginUiState.SigningIn
		viewModelScope.launch {
			_state.value = try {
				authRepository.signInWithGoogle(idToken)
				LoginUiState.Idle
			} catch (e: CancellationException) {
				throw e
			} catch (e: Exception) {
				LoginUiState.Error(e.toUiText())
			}
		}
	}

	fun googleCancelled() {
		_state.value = LoginUiState.Error(UiText.Plain("Você cancelou o login com o Google."))
	}

	fun googleFailed(message: String) {
		_state.value = LoginUiState.Error(UiText.Plain(message))
	}
}
