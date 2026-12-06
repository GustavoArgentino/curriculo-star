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

private fun search(where: String, fields: List<Pair<String, String?>>, gap: (String, String) -> Gap): List<Gap> =
	fields.flatMap { (field, value) ->
		GAP.findAll(value.orEmpty()).map { gap(field, it.value) }.toList()
	}

fun findGaps(detail: ResumeDetail): List<Gap> {
	val resume = detail.data
	val ofResume = search(
		WHERE_IN_RESUME,
		listOf(
			"Título" to resume.title,
			"Nome completo" to resume.fullName,
			"Cidade" to resume.city,
			"E-mail" to resume.email,
			"Telefone" to resume.phone,
			"LinkedIn" to resume.linkedin,
			"Objetivo" to resume.objective,
			"Habilidades" to resume.skills.joinToString(", "),
		),
	) { field, excerpt -> Gap(WHERE_IN_RESUME, field = field, excerpt = excerpt) }
	val ofExperiences = detail.experiences.flatMap { experience ->
		val where = experienceTitle(experience.data)
		search(where, experienceFields(experience.data)) { field, excerpt ->
			Gap(where, experienceId = experience.id, field = field, excerpt = excerpt)
		}
	}
	val ofEducations = detail.educations.flatMap { education ->
		val where = educationTitle(education.data)
		val fields = listOf("Instituição" to education.data.institution, "Curso ou área" to education.data.course)
		search(where, fields) { field, excerpt ->
			Gap(where, educationId = education.id, field = field, excerpt = excerpt)
		}
	}
	val ofCourses = detail.courses.flatMap { course ->
		val where = course.data.name.trim()
		val fields = listOf("Nome do curso" to course.data.name, "Instituição" to course.data.institution)
		search(where, fields) { field, excerpt ->
			Gap(where, courseId = course.id, field = field, excerpt = excerpt)
		}
	}
	return ofResume + ofExperiences + ofEducations + ofCourses
}

fun countGaps(data: ExperienceData): Int =
	experienceFields(data).sumOf { (_, value) -> GAP.findAll(value.orEmpty()).count() }
