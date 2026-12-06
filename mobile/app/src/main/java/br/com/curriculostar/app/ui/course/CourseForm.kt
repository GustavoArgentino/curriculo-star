package br.com.curriculostar.app.ui.course

import br.com.curriculostar.app.data.course.dto.CourseData
import java.time.Year

private const val FIRST_COURSE_YEAR = 1950

data class CourseForm(val texts: Map<CourseField, String> = CourseField.entries.associateWith { "" }) {
	fun value(field: CourseField): String = texts[field].orEmpty()

	private fun number(field: CourseField): Int? = value(field).trim().toIntOrNull()

	fun errors(): Map<CourseField, String> = buildMap {
		if (value(CourseField.NAME).isBlank()) put(CourseField.NAME, "Informe o nome do curso.")
		listOf(CourseField.NAME, CourseField.INSTITUTION).forEach { field ->
			if (value(field).trim().length > field.limit) put(field, "Use no máximo ${field.limit} caracteres.")
		}
		val year = number(CourseField.YEAR)
		when {
			value(CourseField.YEAR).isBlank() -> Unit
			year == null || year < FIRST_COURSE_YEAR -> put(CourseField.YEAR, "Informe um ano a partir de $FIRST_COURSE_YEAR.")
			year > Year.now().value -> put(CourseField.YEAR, "O ano não pode estar no futuro.")
		}
		val hours = number(CourseField.HOURS)
		when {
			value(CourseField.HOURS).isBlank() -> Unit
			hours == null || hours <= 0 -> put(CourseField.HOURS, "A carga horária deve ser maior que zero.")
			hours > CourseField.HOURS.limit -> put(CourseField.HOURS, "Use no máximo ${CourseField.HOURS.limit} horas.")
		}
	}

	fun toData() = CourseData(
		name = value(CourseField.NAME).trim(),
		institution = value(CourseField.INSTITUTION).trim().ifEmpty { null },
		year = number(CourseField.YEAR),
		hours = number(CourseField.HOURS),
	)

	companion object {
		fun from(data: CourseData) = CourseForm(
			mapOf(
				CourseField.NAME to data.name,
				CourseField.INSTITUTION to data.institution.orEmpty(),
				CourseField.YEAR to data.year?.toString().orEmpty(),
				CourseField.HOURS to data.hours?.toString().orEmpty(),
			),
		)
	}
}
