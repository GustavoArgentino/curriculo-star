package br.com.curriculostar.app.ui.resumes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.analysis.AnalysisRepository
import br.com.curriculostar.app.data.analysis.awaitCompletion
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import br.com.curriculostar.app.data.analysis.dto.StarSuggestion
import br.com.curriculostar.app.data.course.dto.CourseRequest
import br.com.curriculostar.app.data.education.dto.EducationLevel
import br.com.curriculostar.app.data.education.dto.EducationRequest
import br.com.curriculostar.app.data.experience.dto.ExperienceRequest
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.data.language.dto.LanguageLevel
import br.com.curriculostar.app.data.language.dto.LanguageRequest
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.data.resume.dto.ResumeData
import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.data.resume.dto.ResumeRequest
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.runWithError
import br.com.curriculostar.app.ui.common.serverErrorText
import br.com.curriculostar.app.ui.common.toUiText
import br.com.curriculostar.app.ui.course.CourseCardState
import br.com.curriculostar.app.ui.course.CourseContent
import br.com.curriculostar.app.ui.course.CourseField
import br.com.curriculostar.app.ui.course.CourseForm
import br.com.curriculostar.app.ui.education.EducationCardState
import br.com.curriculostar.app.ui.education.EducationContent
import br.com.curriculostar.app.ui.education.EducationField
import br.com.curriculostar.app.ui.education.EducationForm
import br.com.curriculostar.app.ui.experience.ExperienceCardState
import br.com.curriculostar.app.ui.experience.ExperienceContent
import br.com.curriculostar.app.ui.experience.ExperienceField
import br.com.curriculostar.app.ui.experience.ExperienceForm
import br.com.curriculostar.app.ui.experience.ImprovementUiState
import br.com.curriculostar.app.ui.language.LanguageCardState
import br.com.curriculostar.app.ui.language.LanguageContent
import br.com.curriculostar.app.ui.language.LanguageField
import br.com.curriculostar.app.ui.language.LanguageForm
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

data class ResumeForm(
	val values: Map<ResumeField, String> = ResumeField.entries.associateWith { "" },
	val skills: List<String> = emptyList(),
	val noFormalExperience: Boolean = false,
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
			skills = skills,
			noFormalExperience = noFormalExperience,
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
			),
			skills = data.skills,
			noFormalExperience = data.noFormalExperience,
		)
	}
}

const val EXPERIENCES_LIMIT = 20
const val EDUCATIONS_LIMIT = 10
const val LANGUAGES_LIMIT = 10
const val COURSES_LIMIT = 20

private val json = Json { ignoreUnknownKeys = true }

private val LIST_ERROR = Regex("""^(experiences|educations|languages|courses)\[(\d+)]\.data\.(\w+)$""")

data class ResumeEditorUiState(
	val loading: Boolean = false,
	val loadError: UiText? = null,
	val form: ResumeForm = ResumeForm(),
	val experiences: List<ExperienceCardState> = emptyList(),
	val educations: List<EducationCardState> = emptyList(),
	val languages: List<LanguageCardState> = emptyList(),
	val courses: List<CourseCardState> = emptyList(),
	val savedContent: SavedContent = SavedContent(ResumeForm(), emptyList(), emptyList(), emptyList(), emptyList()),
	val touchedFields: Set<ResumeField> = emptySet(),
	val serverErrors: Map<ResumeField, String> = emptyMap(),
	val notFound: Boolean = false,
	val skillError: UiText? = null,
	val saving: Boolean = false,
	val saveError: UiText? = null,
	val saved: Boolean = false,
	val improvement: ImprovementUiState = ImprovementUiState.Idle,
	val focusedCardKey: Int? = null,
) {
	val visibleErrors: Map<ResumeField, UiText>
		get() = serverErrors.mapValues { UiText.Plain(it.value) } + form.errors().filterKeys { it in touchedFields }

	val skillSuggestions: List<String>
		get() = skillSuggestionsFor(form.skills)

	val showsExperiences: Boolean
		get() = !form.noFormalExperience

	fun cardKey(id: String): Int? =
		experiences.firstOrNull { it.id == id }?.key ?: educations.firstOrNull { it.id == id }?.key
			?: languages.firstOrNull { it.id == id }?.key ?: courses.firstOrNull { it.id == id }?.key

	val canMarkNoFormalExperience: Boolean
		get() = experiences.isEmpty() && !saving

	val canAddExperience: Boolean
		get() = experiences.size < EXPERIENCES_LIMIT && !saving

	val canAddEducation: Boolean
		get() = educations.size < EDUCATIONS_LIMIT && !saving

	val canAddLanguage: Boolean
		get() = languages.size < LANGUAGES_LIMIT && !saving

	val canAddCourse: Boolean
		get() = courses.size < COURSES_LIMIT && !saving

	val hasUnsavedChanges: Boolean
		get() = !loading && content() != savedContent

	val canSave: Boolean
		get() = !loading && loadError == null && !notFound && !saving &&
			form.errors().isEmpty() && serverErrors.isEmpty() && experiences.all { it.valid } &&
			educations.all { it.valid } && languages.all { it.valid } &&
			courses.all { it.valid }

	fun canImprove(card: ExperienceCardState): Boolean =
		card.id != null && !hasUnsavedChanges && !saving && improvement !is ImprovementUiState.Processing

	fun improvementHint(card: ExperienceCardState): String? =
		if (card.id != null && hasUnsavedChanges) "Salve as alterações do currículo antes: a IA reescreve o texto salvo." else null

	fun content() = SavedContent(
		form,
		experiences.map { ExperienceContent(it.id, it.form) },
		educations.map { EducationContent(it.id, it.form) },
		languages.map { LanguageContent(it.id, it.form) },
		courses.map { CourseContent(it.id, it.form) },
	)
}

class ResumeEditorViewModel(
	private val repository: ResumeRepository,
	private val analyses: AnalysisRepository,
	private val resumeId: String?,
	private val focusedCardId: String? = null,
) : ViewModel(), ResumeEditorActions {

	private val _state = MutableStateFlow(ResumeEditorUiState(loading = resumeId != null))
	val state: StateFlow<ResumeEditorUiState> = _state.asStateFlow()

	private var loadJob: Job? = null
	private var nextKey = 0

	init {
		if (resumeId != null) load()
	}

	override fun load() {
		loadJob?.cancel()
		val id = resumeId ?: return
		_state.update { it.copy(loading = true, loadError = null) }
		loadJob = viewModelScope.launch {
			try {
				show(repository.search(id))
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

	private fun show(resume: ResumeDetail) {
		val form = ResumeForm.from(resume.data)
		val cards = resume.experiences.map { experience ->
			ExperienceCardState(
				key = nextKey++,
				id = experience.id,
				form = ExperienceForm.from(experience.data),
				expanded = experience.id == focusedCardId,
			)
		}
		val educationCards = resume.educations.map { education ->
			EducationCardState(key = nextKey++, id = education.id, form = EducationForm.from(education.data))
		}
		val languageCards = resume.languages.map { language ->
			LanguageCardState(key = nextKey++, id = language.id, form = LanguageForm.from(language.data))
		}
		val courseCards = resume.courses.map { course ->
			CourseCardState(key = nextKey++, id = course.id, form = CourseForm.from(course.data))
		}
		_state.update {
			val loaded = it.copy(
				loading = false,
				form = form,
				experiences = cards,
				educations = educationCards,
				languages = languageCards,
				courses = courseCards,
			)
			loaded.copy(
				savedContent = loaded.content(),
				focusedCardKey = focusedCardId?.let(loaded::cardKey),
			)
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

	override fun addExperience() {
		if (!_state.value.canAddExperience) return
		val card = ExperienceCardState(key = nextKey++, id = null, form = ExperienceForm(), expanded = true)
		_state.update {
			it.copy(
				form = it.form.copy(noFormalExperience = false),
				experiences = it.experiences + card,
				saveError = null,
			)
		}
	}

	override fun markNoFormalExperience(marked: Boolean) {
		if (marked && !_state.value.canMarkNoFormalExperience) return
		_state.update { it.copy(form = it.form.copy(noFormalExperience = marked), saveError = null) }
	}

	override fun removeExperience(key: Int) {
		_state.update { state ->
			state.copy(
				experiences = state.experiences.filterNot { it.key == key },
				saveError = null,
				improvement = if (state.improvement.experienceKey == key) ImprovementUiState.Idle else state.improvement,
			)
		}
	}

	fun focusCard(id: String) {
		_state.update { state ->
			state.copy(
				experiences = state.experiences.map { if (it.id == id) it.copy(expanded = true) else it },
				focusedCardKey = state.cardKey(id),
			)
		}
	}

	override fun cardFocused() {
		_state.update { it.copy(focusedCardKey = null) }
	}

	override fun toggleExperience(key: Int) {
		updateCard(key) { it.copy(expanded = !it.expanded) }
	}

	override fun chooseExperienceType(key: Int, type: ExperienceType) =
		changeCard(key, ExperienceField.TYPE) { it.copy(type = type) }

	override fun changeExperience(key: Int, field: ExperienceField, value: String) =
		changeCard(key, field) { it.copy(texts = it.texts + (field to value)) }

	override fun chooseExperienceStart(key: Int, date: LocalDate) =
		changeCard(key, ExperienceField.START_DATE, ExperienceField.END_DATE) { it.copy(startDate = date) }

	override fun chooseExperienceEnd(key: Int, date: LocalDate) =
		changeCard(key, ExperienceField.END_DATE) { it.copy(endDate = date, current = false) }

	override fun markExperienceAsCurrent(key: Int, current: Boolean) = changeCard(key, ExperienceField.END_DATE) {
		it.copy(current = current, endDate = if (current) null else it.endDate)
	}

	private fun changeCard(key: Int, vararg fields: ExperienceField, change: (ExperienceForm) -> ExperienceForm) {
		updateCard(key) {
			it.copy(
				form = change(it.form),
				touchedFields = it.touchedFields + fields,
				serverErrors = it.serverErrors - fields.toSet(),
			)
		}
		_state.update { it.copy(saveError = null) }
	}

	private fun updateCard(key: Int, change: (ExperienceCardState) -> ExperienceCardState) {
		_state.update { state ->
			state.copy(experiences = state.experiences.map { if (it.key == key) change(it) else it })
		}
	}

	override fun addEducation() {
		if (!_state.value.canAddEducation) return
		val card = EducationCardState(key = nextKey++, id = null, form = EducationForm())
		_state.update { it.copy(educations = it.educations + card, saveError = null) }
	}

	override fun removeEducation(key: Int) {
		_state.update { state -> state.copy(educations = state.educations.filterNot { it.key == key }, saveError = null) }
	}

	override fun chooseEducationLevel(key: Int, level: EducationLevel) =
		changeEducationCard(key, EducationField.LEVEL) { it.copy(level = level) }

	override fun changeEducation(key: Int, field: EducationField, value: String) =
		changeEducationCard(key, field) { it.copy(texts = it.texts + (field to value)) }

	override fun chooseEducationStart(key: Int, date: LocalDate?) =
		changeEducationCard(key, EducationField.START_DATE, EducationField.END_DATE) { it.copy(startDate = date) }

	override fun chooseEducationEnd(key: Int, date: LocalDate?) =
		changeEducationCard(key, EducationField.END_DATE) { it.copy(endDate = date) }

	private fun changeEducationCard(key: Int, vararg fields: EducationField, change: (EducationForm) -> EducationForm) {
		_state.update { state ->
			state.copy(
				educations = state.educations.map { card ->
					if (card.key != key) card
					else card.copy(
						form = change(card.form),
						touchedFields = card.touchedFields + fields,
						serverErrors = card.serverErrors - fields.toSet(),
					)
				},
				saveError = null,
			)
		}
	}

	override fun addLanguage() {
		if (!_state.value.canAddLanguage) return
		val card = LanguageCardState(key = nextKey++, id = null, form = LanguageForm())
		_state.update { it.copy(languages = it.languages + card, saveError = null) }
	}

	override fun removeLanguage(key: Int) {
		_state.update { state -> state.copy(languages = state.languages.filterNot { it.key == key }, saveError = null) }
	}

	override fun changeLanguageName(key: Int, name: String) =
		changeLanguageCard(key, LanguageField.NAME) { it.copy(name = name) }

	override fun chooseLanguageLevel(key: Int, level: LanguageLevel) =
		changeLanguageCard(key, LanguageField.LEVEL) { it.copy(level = level) }

	private fun changeLanguageCard(key: Int, field: LanguageField, change: (LanguageForm) -> LanguageForm) {
		_state.update { state ->
			state.copy(
				languages = state.languages.map { card ->
					if (card.key != key) card
					else card.copy(
						form = change(card.form),
						touchedFields = card.touchedFields + field,
						serverErrors = card.serverErrors - field,
					)
				},
				saveError = null,
			)
		}
	}

	override fun addCourse() {
		if (!_state.value.canAddCourse) return
		val card = CourseCardState(key = nextKey++, id = null, form = CourseForm())
		_state.update { it.copy(courses = it.courses + card, saveError = null) }
	}

	override fun removeCourse(key: Int) {
		_state.update { state -> state.copy(courses = state.courses.filterNot { it.key == key }, saveError = null) }
	}

	override fun changeCourse(key: Int, field: CourseField, value: String) {
		_state.update { state ->
			state.copy(
				courses = state.courses.map { card ->
					if (card.key != key) card
					else card.copy(
						form = card.form.copy(texts = card.form.texts + (field to value)),
						touchedFields = card.touchedFields + field,
						serverErrors = card.serverErrors - field,
					)
				},
				saveError = null,
			)
		}
	}

	override fun improveExperience(key: Int) {
		val resume = resumeId ?: return
		val card = _state.value.experiences.firstOrNull { it.key == key } ?: return
		val experienceId = card.id ?: return
		if (!_state.value.canImprove(card)) return
		_state.update { it.copy(improvement = ImprovementUiState.Processing(key)) }
		viewModelScope.launch {
			runWithError(onFail = { error ->
				_state.update { it.copy(improvement = ImprovementUiState.Failed(key, error.toUiText())) }
			}) {
				val completed = analyses.awaitCompletion(analyses.requestImprovement(resume, experienceId))
				_state.update { state ->
					val current = state.experiences.firstOrNull { it.key == key }
					if (current == null) state.copy(improvement = ImprovementUiState.Idle)
					else state.copy(improvement = improvementOf(key, current.form.value(ExperienceField.DESCRIPTION), completed))
				}
			}
		}
	}

	private fun improvementOf(key: Int, original: String, completed: Analysis?): ImprovementUiState = when {
		completed == null -> ImprovementUiState.Failed(key, ErrorReason.AiTimedOut.toUiText())
		completed.status == AnalysisStatus.ERROR -> ImprovementUiState.Failed(key, serverErrorText(completed.error))
		else -> completed.result
			?.let { runCatching { json.decodeFromJsonElement(StarSuggestion.serializer(), it) }.getOrNull() }
			?.let { ImprovementUiState.Suggested(key, original, it.description) }
			?: ImprovementUiState.Failed(key, ErrorReason.AiBadFormat.toUiText())
	}

	override fun acceptImprovement() {
		val suggested = _state.value.improvement as? ImprovementUiState.Suggested ?: return
		_state.update { it.copy(improvement = ImprovementUiState.Idle) }
		changeExperience(suggested.experienceKey, ExperienceField.DESCRIPTION, suggested.suggestion)
	}

	override fun discardImprovement() {
		_state.update { it.copy(improvement = ImprovementUiState.Idle) }
	}

	override fun save() {
		val current = _state.value
		if (!current.canSave) {
			_state.update { state ->
				state.copy(
					touchedFields = ResumeField.entries.toSet(),
					experiences = state.experiences.map { card ->
						card.copy(
							touchedFields = ExperienceField.entries.toSet(),
							expanded = card.expanded || !card.valid,
						)
					},
					educations = state.educations.map { it.copy(touchedFields = EducationField.entries.toSet()) },
					languages = state.languages.map { it.copy(touchedFields = LanguageField.entries.toSet()) },
					courses = state.courses.map { it.copy(touchedFields = CourseField.entries.toSet()) },
				)
			}
			return
		}
		_state.update { it.copy(saving = true, saveError = null) }
		viewModelScope.launch {
			try {
				val request = ResumeRequest(
					data = current.form.toData(),
					experiences = current.experiences.map { ExperienceRequest(it.id, it.form.toData()) },
					educations = current.educations.map { EducationRequest(it.id, it.form.toData()) },
					languages = current.languages.map { LanguageRequest(it.id, it.form.toData()) },
					courses = current.courses.map { CourseRequest(it.id, it.form.toData()) },
				)
				if (resumeId == null) repository.create(request) else repository.update(resumeId, request)
				_state.update { it.copy(saving = false, saved = true) }
			} catch (e: CancellationException) {
				throw e
			} catch (e: NetworkError) {
				showServerErrors(e)
			} catch (e: Exception) {
				_state.update { it.copy(saving = false, saveError = e.toUiText()) }
			}
		}
	}

	private fun showServerErrors(error: NetworkError) {
		val byField = ResumeField.entries
			.mapNotNull { field -> error.fields["data.${field.apiName}"]?.let { field to it } }
			.toMap()
		val byList = error.fields.entries.mapNotNull { (name, message) ->
			LIST_ERROR.matchEntire(name)?.destructured?.let { (list, index, field) -> ListError(list, index.toInt(), field, message) }
		}
		val byExperience = byList.byCard("experiences", ExperienceField::fromApiName)
		val byEducation = byList.byCard("educations", EducationField::fromApiName)
		val byLanguage = byList.byCard("languages", LanguageField::fromApiName)
		val byCourse = byList.byCard("courses", CourseField::fromApiName)
		_state.update { state ->
			state.copy(
				saving = false,
				serverErrors = byField,
				experiences = state.experiences.mapIndexed { index, card ->
					val errors = byExperience[index] ?: return@mapIndexed card
					card.copy(serverErrors = errors, expanded = true)
				},
				educations = state.educations.mapIndexed { index, card ->
					byEducation[index]?.let { card.copy(serverErrors = it) } ?: card
				},
				languages = state.languages.mapIndexed { index, card ->
					byLanguage[index]?.let { card.copy(serverErrors = it) } ?: card
				},
				courses = state.courses.mapIndexed { index, card ->
					byCourse[index]?.let { card.copy(serverErrors = it) } ?: card
				},
				saveError = if (listOf(byField, byExperience, byEducation, byLanguage, byCourse).all { it.isEmpty() }) error.toUiText() else null,
			)
		}
	}
}
