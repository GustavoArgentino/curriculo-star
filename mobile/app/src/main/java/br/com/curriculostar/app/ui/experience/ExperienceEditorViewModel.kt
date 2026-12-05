package br.com.curriculostar.app.ui.experience

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.dto.ExperienceData
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.toUiText
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ExperienceField(val apiNames: Set<String>, val limit: Int = 0) {
	TYPE(setOf("type")),
	ORGANIZATION(setOf("organization"), 120),
	ROLE(setOf("role"), 120),
	START_DATE(setOf("startDate")),
	END_DATE(setOf("endDate", "periodValid")),
	SITUATION(setOf("situation"), 1000),
	TASK(setOf("task"), 1000),
	ACTION(setOf("action"), 1000),
	RESULT(setOf("result"), 1000),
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

data class ExperienceEditorUiState(
	val loading: Boolean = false,
	val loadError: UiText? = null,
	val notFound: Boolean = false,
	val form: ExperienceForm = ExperienceForm(),
	val touchedFields: Set<ExperienceField> = emptySet(),
	val serverErrors: Map<ExperienceField, String> = emptyMap(),
	val saving: Boolean = false,
	val saveError: UiText? = null,
	val saved: Boolean = false,
) {
	val visibleErrors: Map<ExperienceField, String>
		get() = serverErrors + form.errors().filterKeys { it in touchedFields }

	val canSave: Boolean
		get() = !loading && loadError == null && !notFound && !saving &&
			form.errors().isEmpty() && serverErrors.isEmpty()
}

class ExperienceEditorViewModel(
	private val repository: ExperienceRepository,
	private val resumeId: String,
	private val experienceId: String?,
) : ViewModel() {

	private val _state = MutableStateFlow(ExperienceEditorUiState(loading = experienceId != null))
	val state: StateFlow<ExperienceEditorUiState> = _state.asStateFlow()

	val editing: Boolean = experienceId != null

	private var loadJob: Job? = null

	init {
		if (experienceId != null) load()
	}

	fun load() {
		loadJob?.cancel()
		val id = experienceId ?: return
		_state.update { it.copy(loading = true, loadError = null) }
		loadJob = viewModelScope.launch {
			runWithError(onFail = { error ->
				_state.update {
					if (error.notFound) it.copy(loading = false, notFound = true)
					else it.copy(loading = false, loadError = error.toUiText())
				}
			}) {
				val experience = repository.search(resumeId, id)
				_state.update { it.copy(loading = false, form = ExperienceForm.from(experience.data)) }
			}
		}
	}

	fun chooseType(type: ExperienceType) = change(ExperienceField.TYPE) { it.copy(type = type) }

	fun change(field: ExperienceField, value: String) = change(field) { it.copy(texts = it.texts + (field to value)) }

	fun chooseStartDate(data: LocalDate) = change(ExperienceField.START_DATE, ExperienceField.END_DATE) {
		it.copy(startDate = data)
	}

	fun chooseEndDate(data: LocalDate) = change(ExperienceField.END_DATE) { it.copy(endDate = data, current = false) }

	fun markAsCurrent(current: Boolean) = change(ExperienceField.END_DATE) {
		it.copy(current = current, endDate = if (current) null else it.endDate)
	}

	private fun change(vararg fields: ExperienceField, change: (ExperienceForm) -> ExperienceForm) {
		_state.update {
			it.copy(
				form = change(it.form),
				touchedFields = it.touchedFields + fields,
				serverErrors = it.serverErrors - fields.toSet(),
				saveError = null,
			)
		}
	}

	fun save() {
		val current = _state.value
		if (!current.canSave) return
		_state.update { it.copy(saving = true, saveError = null) }
		viewModelScope.launch {
			runWithError(onFail = { error ->
				val byField = ExperienceField.entries
					.mapNotNull { field -> field.apiNames.firstNotNullOfOrNull { error.fields[it] }?.let { field to it } }
					.toMap()
				_state.update {
					it.copy(
						saving = false,
						serverErrors = byField,
						saveError = if (byField.isEmpty()) error.toUiText() else null,
					)
				}
			}) {
				val data = current.form.toData()
				if (experienceId == null) repository.create(resumeId, data)
				else repository.update(resumeId, experienceId, data)
				_state.update { it.copy(saving = false, saved = true) }
			}
		}
	}
}
