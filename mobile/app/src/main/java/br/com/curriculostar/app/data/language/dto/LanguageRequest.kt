package br.com.curriculostar.app.data.language.dto

import kotlinx.serialization.Serializable

@Serializable
data class LanguageRequest(val id: String?, val data: LanguageData)
