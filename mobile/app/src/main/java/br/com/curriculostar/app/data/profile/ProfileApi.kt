package br.com.curriculostar.app.data.profile

import br.com.curriculostar.app.data.profile.dto.Profile
import retrofit2.http.GET

interface ProfileApi {
	@GET("profiles/me")
	suspend fun myProfile(): Profile
}
