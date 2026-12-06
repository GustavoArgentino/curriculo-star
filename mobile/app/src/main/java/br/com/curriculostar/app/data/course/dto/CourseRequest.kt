package br.com.curriculostar.app.data.course.dto

import kotlinx.serialization.Serializable

@Serializable
data class CourseRequest(val id: String?, val data: CourseData)
