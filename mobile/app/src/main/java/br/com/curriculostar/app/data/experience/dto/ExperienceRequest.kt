package br.com.curriculostar.app.data.experience.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExperienceRequest(val id: String?, val data: ExperienceData)
