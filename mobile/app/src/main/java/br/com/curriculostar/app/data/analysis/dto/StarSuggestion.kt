package br.com.curriculostar.app.data.analysis.dto

import kotlinx.serialization.Serializable

@Serializable
data class StarSuggestion(val situation: String, val task: String, val action: String, val result: String)
