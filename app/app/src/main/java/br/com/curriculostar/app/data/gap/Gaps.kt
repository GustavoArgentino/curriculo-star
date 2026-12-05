package br.com.curriculostar.app.data.gap

import br.com.curriculostar.app.data.experience.Experience
import br.com.curriculostar.app.data.experience.ExperienceData
import br.com.curriculostar.app.data.resume.ResumeData
import kotlinx.serialization.Serializable

@Serializable
data class Gap(val where: String, val experienceId: String? = null, val field: String, val excerpt: String)

private val GAP = Regex("\\[[^\\[\\]]+]")
private const val WHERE_IN_RESUME = "Currículo"

fun experienceTitle(data: ExperienceData): String =
	data.role?.trim()?.takeIf { it.isNotEmpty() }?.let { "$it — ${data.organization.trim()}" } ?: data.organization.trim()

private fun experienceFields(data: ExperienceData) = listOf(
	"Organização" to data.organization,
	"Cargo" to data.role,
	"Situação" to data.situation,
	"Tarefa" to data.task,
	"Ação" to data.action,
	"Resultado" to data.result,
)

private fun search(where: String, experienceId: String?, fields: List<Pair<String, String?>>): List<Gap> =
	fields.flatMap { (field, value) ->
		GAP.findAll(value.orEmpty()).map { Gap(where, experienceId, field, it.value) }.toList()
	}

fun findGaps(resume: ResumeData, experiences: List<Experience>): List<Gap> {
	val ofResume = search(
		WHERE_IN_RESUME,
		null,
		listOf(
			"Título" to resume.title,
			"Nome completo" to resume.fullName,
			"Cidade" to resume.city,
			"E-mail" to resume.email,
			"Telefone" to resume.phone,
			"LinkedIn" to resume.linkedin,
			"Objetivo" to resume.objective,
			"Formação" to resume.education,
			"Habilidades" to resume.skills.joinToString(", "),
		),
	)
	val ofExperiences = experiences.flatMap { experience ->
		search(experienceTitle(experience.data), experience.id, experienceFields(experience.data))
	}
	return ofResume + ofExperiences
}

fun countGaps(data: ExperienceData): Int =
	experienceFields(data).sumOf { (_, value) -> GAP.findAll(value.orEmpty()).count() }
