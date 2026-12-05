package br.com.curriculostar.app.data.resume.dto

import br.com.curriculostar.app.data.experience.dto.Experience
import kotlinx.serialization.Serializable

@Serializable
data class ResumeDetail(
	val id: String,
	val data: ResumeData,
	val experiences: List<Experience>,
	val updatedAt: String,
)
