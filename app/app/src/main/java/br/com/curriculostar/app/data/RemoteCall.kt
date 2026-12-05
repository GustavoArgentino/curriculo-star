package br.com.curriculostar.app.data

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@Serializable
private data class ProblemDetail(val detail: String? = null)

private const val NO_CONNECTION = "Não foi possível conectar ao servidor."
const val UNEXPECTED_ERROR = "Ocorreu um erro inesperado. Tente de novo."

suspend fun <T> remoteCall(json: Json, call: suspend () -> T): T = try {
	call()
} catch (e: CancellationException) {
	throw e
} catch (e: IOException) {
	throw NetworkError(NO_CONNECTION, e)
} catch (e: HttpException) {
	val detail = e.response()?.errorBody()?.string()?.let { body ->
		runCatching { json.decodeFromString<ProblemDetail>(body).detail }.getOrNull()
	}
	throw NetworkError(detail ?: UNEXPECTED_ERROR, e)
} catch (e: Exception) {
	throw NetworkError(UNEXPECTED_ERROR, e)
}
