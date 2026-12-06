package br.com.curriculostar.app.data.gap.dto

import kotlinx.serialization.Serializable

@Serializable
data class Gap(
	val where: String,
	val cardId: String? = null,
	val field: String,
	val excerpt: String,
)
