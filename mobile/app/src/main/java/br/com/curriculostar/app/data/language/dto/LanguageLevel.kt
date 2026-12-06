package br.com.curriculostar.app.data.language.dto

import kotlinx.serialization.Serializable

@Serializable
enum class LanguageLevel(val label: String) {
	BASIC("Básico"),
	INTERMEDIATE("Intermediário"),
	ADVANCED("Avançado"),
	FLUENT("Fluente"),
	NATIVE("Nativo"),
}
