package br.com.curriculostar.app.data.education.dto

import kotlinx.serialization.Serializable

@Serializable
enum class EducationLevel(val label: String) {
	HIGH_SCHOOL("Ensino médio"),
	TECHNICAL("Técnico"),
	TECHNOLOGIST("Tecnólogo"),
	BACHELOR("Graduação"),
	POSTGRADUATE("Pós-graduação"),
}
