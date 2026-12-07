package br.com.curriculostar.app.ui.common

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError

fun Throwable.toUiText(): UiText = (this as? NetworkError)?.reason?.toUiText() ?: ErrorReason.Unexpected.toUiText()

fun ErrorReason.toUiText(): UiText = when (this) {
	ErrorReason.NoConnection -> UiText.Resource(R.string.error_no_connection)
	ErrorReason.DatabaseDown -> UiText.Resource(R.string.error_database_down)
	ErrorReason.Unexpected -> UiText.Resource(R.string.error_unexpected)
	ErrorReason.AiTimedOut -> UiText.Resource(R.string.error_ai_timed_out)
	ErrorReason.AiBadFormat -> UiText.Resource(R.string.error_ai_bad_format)
	is ErrorReason.Server -> UiText.Plain(detail)
}

fun serverErrorText(detail: String?): UiText = (detail?.let(ErrorReason::Server) ?: ErrorReason.Unexpected).toUiText()
