package br.com.curriculostar.app.ui.resumes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeData
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.toUiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResumeForm(
	val values: Map<ResumeField, String> = ResumeField.entries.associateWith { "" },
	val skills: List<String> = emptyList(),
) {
	val title: String get() = value(ResumeField.TITLE)

	fun value(field: ResumeField): String = values.getValue(field)

	fun errors(): Map<ResumeField, UiText> =
		ResumeField.entries.mapNotNull { field -> validateField(field, value(field))?.let { field to it } }.toMap()

	fun toData(): ResumeData {
		fun optional(field: ResumeField) = value(field).trim().ifEmpty { null }
		return ResumeData(
			title = value(ResumeField.TITLE).trim(),
			fullName = value(ResumeField.FULL_NAME).trim(),
			city = optional(ResumeField.CITY),
			email = value(ResumeField.EMAIL).trim(),
			phone = optional(ResumeField.PHONE),
			linkedin = optional(ResumeField.LINKEDIN),
			objective = optional(ResumeField.OBJECTIVE),
			education = optional(ResumeField.EDUCATION),
			skills = skills,
		)
	}

	companion object {
		fun from(data: ResumeData) = ResumeForm(
			values = mapOf(
				ResumeField.TITLE to data.title,
				ResumeField.FULL_NAME to data.fullName,
				ResumeField.CITY to data.city.orEmpty(),
				ResumeField.EMAIL to data.email,
				ResumeField.PHONE to data.phone.orEmpty(),
				ResumeField.LINKEDIN to data.linkedin.orEmpty(),
				ResumeField.OBJECTIVE to data.objective.orEmpty(),
				ResumeField.EDUCATION to data.education.orEmpty(),
			),
			skills = data.skills,
		)
	}
}

data class ResumeEditorUiState(
	val loading: Boolean = false,
	val loadError: UiText? = null,
	val form: ResumeForm = ResumeForm(),
	val touchedFields: Set<ResumeField> = emptySet(),
	val serverErrors: Map<ResumeField, String> = emptyMap(),
	val notFound: Boolean = false,
	val skillError: UiText? = null,
	val saving: Boolean = false,
	val saveError: UiText? = null,
	val saved: Boolean = false,
) {
	val visibleErrors: Map<ResumeField, UiText>
		get() = serverErrors.mapValues { UiText.Plain(it.value) } + form.errors().filterKeys { it in touchedFields }

	val canSave: Boolean
		get() = !loading && loadError == null && !notFound && !saving &&
			form.errors().isEmpty() && serverErrors.isEmpty()
}

class ResumeEditorViewModel(
	private val repository: ResumeRepository,
	private val resumeId: String?,
) : ViewModel(), ResumeEditorActions {

	private val _state = MutableStateFlow(ResumeEditorUiState(loading = resumeId != null))
	val state: StateFlow<ResumeEditorUiState> = _state.asStateFlow()

	val editing: Boolean = resumeId != null

	private var loadJob: Job? = null

	init {
		if (resumeId != null) load()
	}

	override fun load() {
		loadJob?.cancel()
		val id = resumeId ?: return
		_state.update { it.copy(loading = true, loadError = null) }
		loadJob = viewModelScope.launch {
			try {
				val resume = repository.search(id)
				_state.update { it.copy(loading = false, form = ResumeForm.from(resume.data)) }
			} catch (e: CancellationException) {
				throw e
			} catch (e: NetworkError) {
				_state.update {
					if (e.notFound) it.copy(loading = false, notFound = true)
					else it.copy(loading = false, loadError = e.toUiText())
				}
			} catch (e: Exception) {
				_state.update { it.copy(loading = false, loadError = e.toUiText()) }
			}
		}
	}

	override fun change(field: ResumeField, value: String) {
		_state.update {
			it.copy(
				form = it.form.copy(values = it.form.values + (field to value)),
				touchedFields = it.touchedFields + field,
				serverErrors = it.serverErrors - field,
				saveError = null,
			)
		}
	}

	override fun addSkill(text: String): Boolean {
		val skill = text.trim()
		val error = validateNewSkill(skill, _state.value.form.skills)
		_state.update {
			if (error != null) {
				it.copy(skillError = error)
			} else {
				it.copy(
					form = it.form.copy(skills = it.form.skills + skill),
					skillError = null,
				)
			}
		}
		return error == null
	}

	override fun removeSkill(skill: String) {
		_state.update {
			it.copy(
				form = it.form.copy(skills = it.form.skills - skill),
				skillError = null,
			)
		}
	}

	override fun save() {
		val current = _state.value
		if (!current.canSave) {
			_state.update { it.copy(touchedFields = ResumeField.entries.toSet()) }
			return
		}
		_state.update { it.copy(saving = true, saveError = null) }
		viewModelScope.launch {
			try {
				val data = current.form.toData()
				if (resumeId == null) repository.create(data) else repository.update(resumeId, data)
				_state.update { it.copy(saving = false, saved = true) }
			} catch (e: CancellationException) {
				throw e
			} catch (e: NetworkError) {
				val byField = ResumeField.entries
					.mapNotNull { field -> e.fields[field.apiName]?.let { field to it } }
					.toMap()
				_state.update {
					it.copy(
						saving = false,
						serverErrors = byField,
						saveError = if (byField.isEmpty()) e.toUiText() else null,
					)
				}
			} catch (e: Exception) {
				_state.update { it.copy(saving = false, saveError = e.toUiText()) }
			}
		}
	}
}
