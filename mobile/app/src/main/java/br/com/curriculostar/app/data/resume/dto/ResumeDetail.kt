package br.com.curriculostar.app.data.resume.dto

import kotlinx.serialization.Serializable

@Serializable
data class ResumeDetail(val id: String, val data: ResumeData, val updatedAt: String)
