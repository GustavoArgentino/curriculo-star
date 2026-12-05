package br.com.curriculostar.app.data.status

import br.com.curriculostar.app.data.status.dto.ServerStatus
import retrofit2.http.GET

interface StatusApi {
	@GET("actuator/health")
	suspend fun status(): ServerStatus
}
