package br.com.curriculostar.app.data.resume.dto

import br.com.curriculostar.app.data.course.dto.Course
import br.com.curriculostar.app.data.education.dto.Education
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.language.dto.Language
import kotlinx.serialization.Serializable

@Serializable
data class ResumeDetail(
	val id: String,
	val data: ResumeData,
	val experiences: List<Experience>,
	val educations: List<Education>,
	val languages: List<Language>,
	val courses: List<Course>,
	val updatedAt: String,
)
