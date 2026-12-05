package br.com.curriculostar.app.data.status

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.remoteCall
import br.com.curriculostar.app.data.status.dto.ServerStatus
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class RemoteStatusRepository(private val api: StatusApi, private val json: Json) : StatusRepository {
	override suspend fun getStatus(): ServerStatus = try {
		remoteCall(json) { api.status() }
	} catch (e: NetworkError) {
		if ((e.cause as? HttpException)?.code() == 503) throw NetworkError(ErrorReason.DatabaseDown, e) else throw e
	}
}
