package br.com.curriculostar.app.data.education.dto

import kotlinx.serialization.Serializable

@Serializable
data class EducationRequest(val id: String?, val data: EducationData)
