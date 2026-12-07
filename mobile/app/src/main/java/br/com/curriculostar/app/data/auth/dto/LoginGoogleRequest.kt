package br.com.curriculostar.app.data.auth.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginGoogleRequest(@SerialName("id_token") val idToken: String)
