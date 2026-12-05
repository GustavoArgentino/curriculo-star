package br.com.curriculostar.app.data

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@Serializable
private data class ProblemDetail(val detail: String? = null)

suspend fun <T> remoteCall(json: Json, call: suspend () -> T): T = try {
	call()
} catch (e: CancellationException) {
	throw e
} catch (e: IOException) {
	throw NetworkError(ErrorReason.NoConnection, e)
} catch (e: HttpException) {
	val detail = e.response()?.errorBody()?.string()?.let { body ->
		runCatching { json.decodeFromString<ProblemDetail>(body).detail }.getOrNull()
	}
	throw NetworkError(detail?.let(ErrorReason::Server) ?: ErrorReason.Unexpected, e)
} catch (e: Exception) {
	throw NetworkError(ErrorReason.Unexpected, e)
}
