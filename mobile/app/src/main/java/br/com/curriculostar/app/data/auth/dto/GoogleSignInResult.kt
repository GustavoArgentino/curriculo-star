package br.com.curriculostar.app.data.auth.dto

sealed interface GoogleSignInResult {
	data class Token(val idToken: String) : GoogleSignInResult
	data object Cancelled : GoogleSignInResult
	data object NotConfigured : GoogleSignInResult
	data object NoAccount : GoogleSignInResult
	data object UnexpectedResponse : GoogleSignInResult
	data object Unavailable : GoogleSignInResult
}
