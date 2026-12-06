package br.com.curriculostar.app.data.language.dto

import kotlinx.serialization.Serializable

@Serializable
data class LanguageData(val name: String, val level: LanguageLevel)
