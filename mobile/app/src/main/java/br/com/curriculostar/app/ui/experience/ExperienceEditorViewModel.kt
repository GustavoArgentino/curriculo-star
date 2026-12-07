package br.com.curriculostar.app.ui.experience

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.toUiText
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExperienceEditorViewModel(
	private val repository: ExperienceRepository,
	private val resumeId: String,
	private val experienceId: String?,
) : ViewModel(), ExperienceEditorActions {

	private val _state = MutableStateFlow(ExperienceEditorUiState(loading = experienceId != null))
	val state: StateFlow<ExperienceEditorUiState> = _state.asStateFlow()

	val editing: Boolean = experienceId != null

	private var loadJob: Job? = null

	init {
		if (experienceId != null) load()
	}

	override fun load() {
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

	override fun chooseType(type: ExperienceType) = change(ExperienceField.TYPE) { it.copy(type = type) }

	override fun change(field: ExperienceField, value: String) = change(field) { it.copy(texts = it.texts + (field to value)) }

	override fun chooseStartDate(data: LocalDate) = change(ExperienceField.START_DATE, ExperienceField.END_DATE) {
		it.copy(startDate = data)
	}

	override fun chooseEndDate(data: LocalDate) = change(ExperienceField.END_DATE) { it.copy(endDate = data, current = false) }

	override fun markAsCurrent(current: Boolean) = change(ExperienceField.END_DATE) {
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

	override fun save() {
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
