package br.com.curriculostar.app.data.language.dto

import kotlinx.serialization.Serializable

@Serializable
data class Language(val id: String, val data: LanguageData)
