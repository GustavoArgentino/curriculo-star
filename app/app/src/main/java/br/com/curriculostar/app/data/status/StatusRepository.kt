package br.com.curriculostar.app.data.status

import kotlinx.serialization.Serializable

@Serializable
data class ServerStatus(val server: String, val database: String)

interface StatusRepository {
	suspend fun query(): ServerStatus
}
