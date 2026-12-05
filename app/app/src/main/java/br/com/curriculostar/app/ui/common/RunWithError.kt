package br.com.curriculostar.app.ui.common

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import kotlinx.coroutines.CancellationException

suspend fun runWithError(onFail: (NetworkError) -> Unit, action: suspend () -> Unit) {
	try {
		action()
	} catch (e: CancellationException) {
		throw e
	} catch (e: NetworkError) {
		onFail(e)
	} catch (e: Exception) {
		onFail(NetworkError(e.message ?: UNEXPECTED_ERROR, e))
	}
}
