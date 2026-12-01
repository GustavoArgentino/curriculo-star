package br.com.curriculostar.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import br.com.curriculostar.app.data.auth.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
	data object Idle : LoginUiState
	data object SigningIn : LoginUiState
	data class Error(val message: String) : LoginUiState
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
				LoginUiState.Error(e.message ?: UNEXPECTED_ERROR)
			}
		}
	}

	fun googleCancelled() {
		_state.value = LoginUiState.Error("Você cancelou o login com o Google.")
	}

	fun googleFailed(message: String) {
		_state.value = LoginUiState.Error(message)
	}
}
