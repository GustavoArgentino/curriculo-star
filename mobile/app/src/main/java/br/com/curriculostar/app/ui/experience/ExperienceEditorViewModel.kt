package br.com.curriculostar.app.ui.experience

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.awaitCompletion
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import br.com.curriculostar.app.data.analysis.dto.StarSuggestion
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.serverErrorText
import br.com.curriculostar.app.ui.common.toUiText
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class ExperienceEditorViewModel(
	private val repository: ExperienceRepository,
	private val analyses: AnalysisRepository,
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
				val form = ExperienceForm.from(experience.data)
				_state.update { it.copy(loading = false, form = form, savedForm = form) }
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

	override fun improveWithAi() {
		val id = experienceId ?: return
		if (!_state.value.canImproveWithAi) return
		_state.update { it.copy(improvement = ImprovementUiState.Processing) }
		viewModelScope.launch {
			runWithError(onFail = { error ->
				_state.update { it.copy(improvement = ImprovementUiState.Failed(error.toUiText())) }
			}) {
				val request = analyses.requestImprovement(resumeId, id)
				val completed = analyses.awaitCompletion(request)
				val improvement = when {
					completed == null -> ImprovementUiState.Failed(ErrorReason.AiTimedOut.toUiText())
					completed.status == AnalysisStatus.ERROR -> ImprovementUiState.Failed(serverErrorText(completed.error))
					else -> completed.result
						?.let { runCatching { Json.decodeFromJsonElement(StarSuggestion.serializer(), it) }.getOrNull() }
						?.let { ImprovementUiState.Suggested(it) }
						?: ImprovementUiState.Failed(ErrorReason.AiBadFormat.toUiText())
				}
				_state.update { it.copy(improvement = improvement) }
			}
		}
	}

	override fun acceptSuggestion(field: ExperienceField) {
		val suggested = _state.value.improvement as? ImprovementUiState.Suggested ?: return
		change(field, suggested.suggestion.value(field))
		_state.update { it.copy(improvement = suggested.copy(accepted = suggested.accepted + field)) }
	}

	override fun acceptAll() {
		STAR_SUGGESTION_FIELDS.forEach(::acceptSuggestion)
	}

	override fun discardSuggestion() {
		val current = _state.value
		val suggested = current.improvement as? ImprovementUiState.Suggested
		val saved = current.savedForm
		if (suggested != null && saved != null) {
			suggested.accepted.forEach { field -> change(field, saved.value(field)) }
		}
		_state.update { it.copy(improvement = ImprovementUiState.Ready) }
	}

	override fun completeSuggestion() {
		_state.update { it.copy(improvement = ImprovementUiState.Ready) }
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
				_state.update { it.copy(saving = false, saved = true, savedForm = current.form) }
			}
		}
	}
}
