package br.com.curriculostar.app.ui.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.auth.AuthRepository
import br.com.curriculostar.app.data.auth.GoogleSignIn
import br.com.curriculostar.app.data.auth.dto.GoogleSignInResult
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
	private val authRepository: AuthRepository,
	private val googleSignIn: GoogleSignIn,
) : ViewModel() {

	private val _state = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
	val state: StateFlow<LoginUiState> = _state.asStateFlow()

	fun signIn(context: Context) {
		viewModelScope.launch {
			when (val result = googleSignIn.idToken(context)) {
				is GoogleSignInResult.Token -> sendToServer(result.idToken)
				else -> _state.value = LoginUiState.Error(UiText.Resource(googleFailureMessage(result)))
			}
		}
	}

	private suspend fun sendToServer(idToken: String) {
		_state.value = LoginUiState.SigningIn
		_state.value = try {
			authRepository.signInWithGoogle(idToken)
			LoginUiState.Idle
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			LoginUiState.Error(e.toUiText())
		}
	}

	private fun googleFailureMessage(result: GoogleSignInResult): Int = when (result) {
		GoogleSignInResult.Cancelled -> R.string.login_google_cancelled
		GoogleSignInResult.NotConfigured -> R.string.login_google_not_configured
		GoogleSignInResult.NoAccount -> R.string.login_google_no_account
		GoogleSignInResult.UnexpectedResponse, is GoogleSignInResult.Token -> R.string.login_google_unexpected
		GoogleSignInResult.Unavailable -> R.string.login_google_unavailable
	}
}
