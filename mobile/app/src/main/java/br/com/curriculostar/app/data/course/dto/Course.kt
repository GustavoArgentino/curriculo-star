package br.com.curriculostar.app.data.course.dto

import kotlinx.serialization.Serializable

@Serializable
data class Course(val id: String, val data: CourseData)
