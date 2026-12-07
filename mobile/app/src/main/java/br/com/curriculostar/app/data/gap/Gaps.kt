package br.com.curriculostar.app.data.gap

import br.com.curriculostar.app.data.education.dto.EducationData
import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.gap.dto.Gap
import br.com.curriculostar.app.data.resume.dto.ResumeDetail

private val GAP = Regex("\\[[^\\[\\]]+]")
private const val WHERE_IN_RESUME = "Currículo"

fun experienceTitle(data: ExperienceData): String =
	data.role?.trim()?.takeIf { it.isNotEmpty() }?.let { "$it — ${data.organization.trim()}" } ?: data.organization.trim()

private fun experienceFields(data: ExperienceData) = listOf(
	"Organização" to data.organization,
	"Cargo" to data.role,
	"O que você fazia" to data.description,
)

private fun educationTitle(data: EducationData): String = "${data.course.trim()} — ${data.institution.trim()}"

private fun search(where: String, cardId: String?, fields: List<Pair<String, String?>>): List<Gap> =
	fields.flatMap { (field, value) ->
		GAP.findAll(value.orEmpty()).map { Gap(where, cardId, field, it.value) }.toList()
	}

fun findGaps(detail: ResumeDetail): List<Gap> {
	val resume = detail.data
	val ofResume = search(
		where = WHERE_IN_RESUME,
		cardId = null,
		fields = listOf(
			"Título" to resume.title,
			"Nome completo" to resume.fullName,
			"Cidade" to resume.city,
			"E-mail" to resume.email,
			"Telefone" to resume.phone,
			"LinkedIn" to resume.linkedin,
			"Objetivo" to resume.objective,
			"Habilidades" to resume.skills.joinToString(", "),
		),
	)
	val ofExperiences = detail.experiences.flatMap { experience ->
		search(experienceTitle(experience.data), experience.id, experienceFields(experience.data))
	}
	val ofEducations = detail.educations.flatMap { education ->
		val fields = listOf("Instituição" to education.data.institution, "Curso ou área" to education.data.course)
		search(educationTitle(education.data), education.id, fields)
	}
	val ofCourses = detail.courses.flatMap { course ->
		val fields = listOf("Nome do curso" to course.data.name, "Instituição" to course.data.institution)
		search(course.data.name.trim(), course.id, fields)
	}
	val ofLanguages = detail.languages.flatMap { language ->
		search(language.data.name.trim(), language.id, listOf("Idioma" to language.data.name))
	}
	return ofResume + ofExperiences + ofEducations + ofCourses + ofLanguages
}

fun countGaps(data: ExperienceData): Int =
	experienceFields(data).sumOf { (_, value) -> GAP.findAll(value.orEmpty()).count() }
