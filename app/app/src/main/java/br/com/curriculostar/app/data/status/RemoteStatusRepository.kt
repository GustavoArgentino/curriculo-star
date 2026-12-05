package br.com.curriculostar.app.data.status

import br.com.curriculostar.app.data.remoteCall
import kotlinx.serialization.json.Json
import retrofit2.http.GET

interface StatusApi {
	@GET("status")
	suspend fun status(): ServerStatus
}

class RemoteStatusRepository(private val api: StatusApi, private val json: Json) : StatusRepository {
	override suspend fun query(): ServerStatus = remoteCall(json) { api.status() }
}
