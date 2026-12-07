package br.com.curriculostar.app.data.auth

import br.com.curriculostar.app.data.auth.dto.LoginGoogleRequest
import br.com.curriculostar.app.data.auth.dto.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
	@POST("auth/google")
	suspend fun signInWithGoogle(@Body request: LoginGoogleRequest): LoginResponse
}
