package br.com.curriculostar.app.data.resume.dto

import br.com.curriculostar.app.data.course.dto.CourseRequest
import br.com.curriculostar.app.data.education.dto.EducationRequest
import br.com.curriculostar.app.data.experience.dto.ExperienceRequest
import br.com.curriculostar.app.data.language.dto.LanguageRequest
import kotlinx.serialization.Serializable

@Serializable
data class ResumeRequest(
	val data: ResumeData,
	val experiences: List<ExperienceRequest>,
	val educations: List<EducationRequest>,
	val languages: List<LanguageRequest>,
	val courses: List<CourseRequest>,
)
