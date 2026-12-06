package br.com.curriculostar.app.data.resume.dto

import kotlinx.serialization.Serializable

@Serializable
data class ResumeData(
	val title: String,
	val fullName: String,
	val city: String?,
	val email: String,
	val phone: String?,
	val linkedin: String?,
	val objective: String?,
	val skills: List<String>,
	val noFormalExperience: Boolean = false,
)
