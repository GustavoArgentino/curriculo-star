package br.com.curriculostar.app.data.status

import br.com.curriculostar.app.data.status.dto.ServerStatus

interface StatusRepository {
	suspend fun getStatus(): ServerStatus
}
