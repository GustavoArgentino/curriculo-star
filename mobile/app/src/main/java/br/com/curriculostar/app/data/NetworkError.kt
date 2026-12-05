package br.com.curriculostar.app.data

class NetworkError(
	val reason: ErrorReason,
	cause: Throwable? = null,
	val status: Int? = null,
	val fields: Map<String, String> = emptyMap(),
) : Exception(reason.toString(), cause) {
	val notFound: Boolean get() = status == 404
}
