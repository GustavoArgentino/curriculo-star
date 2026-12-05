package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import java.time.LocalDate

enum class ExperienceField(val apiNames: Set<String>, val limit: Int = 0) {
	TYPE(setOf("type")),
	ORGANIZATION(setOf("organization"), 120),
	ROLE(setOf("role"), 120),
	START_DATE(setOf("startDate")),
	END_DATE(setOf("endDate", "periodValid")),
	SITUATION(setOf("situation"), 1000),
	TASK(setOf("task"), 1000),
	ACTION(setOf("action"), 1000),
	RESULT(setOf("result"), 1000);

	companion object {
		fun fromApiName(name: String): ExperienceField? = entries.firstOrNull { name in it.apiNames }
	}
}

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

	fun errors(): Map<ExperienceField, String> = buildMap {
		if (type == null) put(ExperienceField.TYPE, "Escolha o tipo da experiência.")
		if (value(ExperienceField.ORGANIZATION).isBlank()) put(ExperienceField.ORGANIZATION, "Informe a organização.")
		TEXT_FIELDS.forEach { field ->
			if (value(field).trim().length > field.limit) put(field, "Use no máximo ${field.limit} caracteres.")
		}
		if (startDate == null) put(ExperienceField.START_DATE, "Informe a data de início.")
		when {
			!current && endDate == null -> put(ExperienceField.END_DATE, "Informe a data de fim ou marque como atual.")
			!current && startDate != null && endDate != null && endDate.isBefore(startDate) ->
				put(ExperienceField.END_DATE, "A data de fim não pode ser anterior à de início.")
		}
	}

	fun summary(): String = listOf(
		value(ExperienceField.ROLE).trim(),
		value(ExperienceField.ORGANIZATION).trim(),
		startDate?.let { describePeriod(it.toString(), if (current) null else endDate?.toString()) }.orEmpty(),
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
