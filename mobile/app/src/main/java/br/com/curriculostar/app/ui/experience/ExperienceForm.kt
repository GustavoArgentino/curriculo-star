package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.UiText
import java.time.LocalDate

private val TEXT_FIELDS = listOf(
	ExperienceField.ORGANIZATION,
	ExperienceField.ROLE,
	ExperienceField.SITUATION,
	ExperienceField.TASK,
	ExperienceField.ACTION,
	ExperienceField.RESULT,
)

data class ExperienceForm(
	val type: ExperienceType? = null,
	val texts: Map<ExperienceField, String> = TEXT_FIELDS.associateWith { "" },
	val startDate: LocalDate? = null,
	val endDate: LocalDate? = null,
	val current: Boolean = true,
) {
	fun value(field: ExperienceField): String = texts[field].orEmpty()

	fun errors(): Map<ExperienceField, UiText> = buildMap {
		if (type == null) put(ExperienceField.TYPE, UiText.Resource(R.string.experience_type_required))
		if (value(ExperienceField.ORGANIZATION).isBlank()) {
			put(ExperienceField.ORGANIZATION, UiText.Resource(R.string.experience_organization_required))
		}
		TEXT_FIELDS.forEach { field ->
			if (value(field).trim().length > field.limit) put(field, UiText.Resource(R.string.field_too_long, listOf(field.limit)))
		}
		if (startDate == null) put(ExperienceField.START_DATE, UiText.Resource(R.string.experience_start_required))
		when {
			!current && endDate == null -> put(ExperienceField.END_DATE, UiText.Resource(R.string.experience_end_required))
			!current && startDate != null && endDate != null && endDate.isBefore(startDate) ->
				put(ExperienceField.END_DATE, UiText.Resource(R.string.experience_end_before_start))
		}
	}

	fun summary(currentLabel: String): String = listOf(
		value(ExperienceField.ROLE).trim(),
		value(ExperienceField.ORGANIZATION).trim(),
		startDate?.let { describePeriod(it.toString(), if (current) null else endDate?.toString(), currentLabel) }.orEmpty(),
	).filter { it.isNotEmpty() }.joinToString(" · ")

	fun toData(): ExperienceData {
		fun optional(field: ExperienceField) = value(field).trim().ifEmpty { null }
		return ExperienceData(
			type = requireNotNull(type),
			organization = value(ExperienceField.ORGANIZATION).trim(),
			role = optional(ExperienceField.ROLE),
			startDate = requireNotNull(startDate).toString(),
			endDate = if (current) null else endDate?.toString(),
			situation = optional(ExperienceField.SITUATION),
			task = optional(ExperienceField.TASK),
			action = optional(ExperienceField.ACTION),
			result = optional(ExperienceField.RESULT),
		)
	}

	companion object {
		fun from(data: ExperienceData) = ExperienceForm(
			type = data.type,
			texts = mapOf(
				ExperienceField.ORGANIZATION to data.organization,
				ExperienceField.ROLE to data.role.orEmpty(),
				ExperienceField.SITUATION to data.situation.orEmpty(),
				ExperienceField.TASK to data.task.orEmpty(),
				ExperienceField.ACTION to data.action.orEmpty(),
				ExperienceField.RESULT to data.result.orEmpty(),
			),
			startDate = LocalDate.parse(data.startDate),
			endDate = data.endDate?.let(LocalDate::parse),
			current = data.endDate == null,
		)
	}
}
