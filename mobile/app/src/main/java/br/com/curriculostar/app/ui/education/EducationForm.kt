package br.com.curriculostar.app.ui.education

import br.com.curriculostar.app.data.education.dto.EducationData
import br.com.curriculostar.app.data.education.dto.EducationLevel
import java.time.LocalDate

private val TEXT_FIELDS = listOf(EducationField.INSTITUTION, EducationField.COURSE)

data class EducationForm(
	val level: EducationLevel? = null,
	val texts: Map<EducationField, String> = TEXT_FIELDS.associateWith { "" },
	val startDate: LocalDate? = null,
	val endDate: LocalDate? = null,
) {
	fun value(field: EducationField): String = texts[field].orEmpty()

	fun errors(): Map<EducationField, String> = buildMap {
		if (value(EducationField.INSTITUTION).isBlank()) put(EducationField.INSTITUTION, "Informe a instituição.")
		if (value(EducationField.COURSE).isBlank()) put(EducationField.COURSE, "Informe o curso ou a área.")
		TEXT_FIELDS.forEach { field ->
			if (value(field).trim().length > field.limit) put(field, "Use no máximo ${field.limit} caracteres.")
		}
		if (level == null) put(EducationField.LEVEL, "Escolha o nível da formação.")
		if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
			put(EducationField.END_DATE, "A data de fim não pode ser anterior à de início.")
		}
	}

	fun toData() = EducationData(
		institution = value(EducationField.INSTITUTION).trim(),
		course = value(EducationField.COURSE).trim(),
		level = requireNotNull(level),
		startDate = startDate?.toString(),
		endDate = endDate?.toString(),
	)

	companion object {
		fun from(data: EducationData) = EducationForm(
			level = data.level,
			texts = mapOf(
				EducationField.INSTITUTION to data.institution,
				EducationField.COURSE to data.course,
			),
			startDate = data.startDate?.let(LocalDate::parse),
			endDate = data.endDate?.let(LocalDate::parse),
		)
	}
}
