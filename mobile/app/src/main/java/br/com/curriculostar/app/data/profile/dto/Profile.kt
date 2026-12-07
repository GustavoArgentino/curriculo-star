package br.com.curriculostar.app.data.profile.dto

import kotlinx.serialization.Serializable

@Serializable
data class Profile(val name: String, val email: String)
