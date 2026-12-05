package br.com.curriculostar.app.data

import br.com.curriculostar.app.data.gap.Gap

class NetworkError(
	message: String,
	cause: Throwable? = null,
	val status: Int? = null,
	val fields: Map<String, String> = emptyMap(),
	val gaps: List<Gap> = emptyList(),
) : Exception(message, cause) {
	val notFound: Boolean get() = status == 404
}
