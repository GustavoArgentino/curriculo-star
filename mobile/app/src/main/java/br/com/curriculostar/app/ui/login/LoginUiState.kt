package br.com.curriculostar.app.ui.login

import br.com.curriculostar.app.ui.common.UiText

sealed interface LoginUiState {
	data object Idle : LoginUiState
	data object SigningIn : LoginUiState
	data class Error(val message: UiText) : LoginUiState
}
