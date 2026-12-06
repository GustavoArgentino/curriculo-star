package br.com.curriculostar.app.data.course.dto

import kotlinx.serialization.Serializable

@Serializable
data class CourseData(
	val name: String,
	val institution: String?,
	val year: Int?,
	val hours: Int?,
)
