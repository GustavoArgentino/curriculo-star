package br.com.curriculostar.app.ui.common

import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import kotlinx.coroutines.CancellationException

suspend fun <T> asUiState(load: suspend () -> T): UiState<T> = try {
	UiState.Success(load())
} catch (e: CancellationException) {
	throw e
} catch (e: Exception) {
	UiState.Error(e.message ?: UNEXPECTED_ERROR)
}
