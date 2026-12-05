package br.com.curriculostar.app.data

import android.util.Log
import br.com.curriculostar.app.data.gap.dto.Gap
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@Serializable
private data class InvalidField(val field: String, val message: String)

@Serializable
private data class ProblemDetail(
	val detail: String? = null,
	val fields: List<InvalidField> = emptyList(),
	val gaps: List<Gap> = emptyList(),
)

suspend fun <T> remoteCall(json: Json, call: suspend () -> T): T = try {
	call()
} catch (e: CancellationException) {
	throw e
} catch (e: IOException) {
	throw NetworkError(ErrorReason.NoConnection, e)
} catch (e: HttpException) {
	val problem = e.response()?.errorBody()?.string()?.let { body ->
		runCatching { json.decodeFromString<ProblemDetail>(body) }.getOrNull()
	}
	throw NetworkError(
		reason = problem?.detail?.let(ErrorReason::Server) ?: ErrorReason.Unexpected,
		cause = e,
		status = e.code(),
		fields = problem?.fields.orEmpty().associate { it.field to it.message },
		gaps = problem?.gaps.orEmpty(),
	)
} catch (e: Exception) {
	Log.e("RemoteCall", "Unexpected failure in a server call", e)
	throw NetworkError(ErrorReason.Unexpected, e)
}
