package br.com.curriculostar.app.data

import br.com.curriculostar.app.data.gap.dto.Gap

class NetworkError(
	val reason: ErrorReason,
	cause: Throwable? = null,
	val status: Int? = null,
	val fields: Map<String, String> = emptyMap(),
	val gaps: List<Gap> = emptyList(),
) : Exception(reason.toString(), cause) {
	val notFound: Boolean get() = status == 404
}
