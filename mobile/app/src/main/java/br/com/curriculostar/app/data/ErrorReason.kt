package br.com.curriculostar.app.data

sealed interface ErrorReason {
	data object NoConnection : ErrorReason
	data object DatabaseDown : ErrorReason
	data object Unexpected : ErrorReason
	data object AiTimedOut : ErrorReason
	data object AiBadFormat : ErrorReason
	data class Server(val detail: String) : ErrorReason
}
