package br.com.curriculostar.app.data.resume.dto

import kotlinx.serialization.Serializable

@Serializable
data class ResumeSummary(val id: String, val title: String, val updatedAt: String)
