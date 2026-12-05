package br.com.curriculostar.app.data.auth.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
	@SerialName("access_token") val accessToken: String,
	@SerialName("expires_at") val expiresAt: String,
)
