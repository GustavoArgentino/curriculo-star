package br.com.curriculostar.app.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed interface UiText {
	data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
	data class Plain(val text: String) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
	is UiText.Resource -> stringResource(id, *args.toTypedArray())
	is UiText.Plain -> text
}
