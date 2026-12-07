package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.course.dto.Course
import br.com.curriculostar.app.data.course.dto.CourseData
import br.com.curriculostar.app.data.education.dto.Education
import br.com.curriculostar.app.data.education.dto.EducationLevel
import br.com.curriculostar.app.data.language.dto.Language
import br.com.curriculostar.app.data.language.dto.LanguageData
import br.com.curriculostar.app.data.language.dto.LanguageLevel
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.testutil.FakeAnalysisRepository
import br.com.curriculostar.app.testutil.FakeResumeRepository
import br.com.curriculostar.app.testutil.analysisInProgress
import br.com.curriculostar.app.testutil.completedImprovement
import br.com.curriculostar.app.testutil.failedAnalysis
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleData
import br.com.curriculostar.app.testutil.sampleEducation
import br.com.curriculostar.app.testutil.sampleExperience
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.course.CourseField
import br.com.curriculostar.app.ui.education.EducationField
import br.com.curriculostar.app.ui.language.LanguageField
import br.com.curriculostar.app.ui.experience.ExperienceField
import br.com.curriculostar.app.ui.experience.ImprovementUiState
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ResumeEditorViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val repository = FakeResumeRepository()
	private val analyses = FakeAnalysisRepository()

	private fun ResumeEditorViewModel.fillRequired() {
		change(ResumeField.TITLE, "Estágio em TI")
		change(ResumeField.FULL_NAME, "Ana Souza")
		change(ResumeField.EMAIL, "ana@exemplo.com")
	}

	private fun ResumeEditorViewModel.addFilledExperience(organization: String): Int {
		addExperience()
		val key = state.value.experiences.last().key
		chooseExperienceType(key, ExperienceType.INTERNSHIP)
		changeExperience(key, ExperienceField.ORGANIZATION, organization)
		chooseExperienceStart(key, LocalDate.of(2025, 3, 1))
		return key
	}

	private fun loadedWithTwoExperiences(): ResumeEditorViewModel {
		repository.resumes["c1"] = sampleData()
		repository.experiences["c1"] = listOf(
			Experience("e1", sampleExperience("IFSP")),
			Experience("e2", sampleExperience("Prefeitura")),
		)
		return ResumeEditorViewModel(repository, analyses, resumeId = "c1")
	}

	@Test
	fun `new form shows no errors before touching the fields and cannot be saved`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		val state = viewModel.state.value
		assertEquals(emptyMap<ResumeField, UiText>(), state.visibleErrors)
		assertFalse(state.canSave)
	}

	@Test
	fun `shows the error below the field when the email is invalid`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()

		viewModel.change(ResumeField.EMAIL, "ana@")

		assertEquals(UiText.Resource(R.string.email_invalid), viewModel.state.value.visibleErrors[ResumeField.EMAIL])
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `title longer than 80 characters cannot be saved`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()

		viewModel.change(ResumeField.TITLE, "a".repeat(81))

		assertEquals(UiText.Resource(R.string.field_too_long, listOf(80)), viewModel.state.value.visibleErrors[ResumeField.TITLE])
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `adds and removes skills within the limits`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		viewModel.addSkill("  Kotlin ")
		viewModel.addSkill("kotlin")
		assertEquals(UiText.Resource(R.string.skill_duplicate), viewModel.state.value.skillError)
		viewModel.addSkill("Excel")
		viewModel.removeSkill("Kotlin")
		viewModel.addSkill("a".repeat(41))

		assertEquals(listOf("Excel"), viewModel.state.value.form.skills)
		assertEquals(UiText.Resource(R.string.skill_too_long, listOf(40)), viewModel.state.value.skillError)
	}

	@Test
	fun `does not accept more than 30 skills`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		repeat(31) { viewModel.addSkill("Habilidade $it") }

		assertEquals(30, viewModel.state.value.form.skills.size)
		assertEquals(UiText.Resource(R.string.skills_too_many, listOf(30)), viewModel.state.value.skillError)
	}

	@Test
	fun `saving a new resume creates it on the server`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addSkill("Kotlin")

		assertTrue(viewModel.state.value.canSave)
		viewModel.save()
		assertTrue(viewModel.state.value.saving)
		advanceUntilIdle()

		assertTrue(viewModel.state.value.saved)
		val saved = repository.resumes.values.single()
		assertEquals("Estágio em TI", saved.title)
		assertEquals(null, saved.city)
		assertEquals(listOf("Kotlin"), saved.skills)
	}

	@Test
	fun `edit loads the resume and save updates the same id`() = runTest(mainRule.dispatcher) {
		repository.resumes["c7"] = sampleData("Estágio em TI")
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c7")
		assertTrue(viewModel.state.value.loading)
		advanceUntilIdle()

		assertEquals("Estágio em TI", viewModel.state.value.form.title)
		viewModel.change(ResumeField.TITLE, "Desenvolvedor Júnior")
		viewModel.save()
		advanceUntilIdle()

		assertEquals(setOf("c7"), repository.resumes.keys)
		assertEquals("Desenvolvedor Júnior", repository.resumes.getValue("c7").title)
	}

	@Test
	fun `shows the message when the server rejects the save`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		repository.failure = ErrorReason.Server("A requisição tem dados inválidos.")

		viewModel.save()
		advanceUntilIdle()

		assertFalse(viewModel.state.value.saved)
		assertFalse(viewModel.state.value.saving)
		assertEquals(UiText.Plain("A requisição tem dados inválidos."), viewModel.state.value.saveError)
	}

	@Test
	fun `shows the server reported error below the field`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		repository.errorWithFields = NetworkError(
			ErrorReason.Server("A requisição tem dados inválidos."),
			status = 400,
			fields = mapOf("data.email" to "Informe um e-mail válido."),
		)

		viewModel.save()
		advanceUntilIdle()

		assertEquals(UiText.Plain("Informe um e-mail válido."), viewModel.state.value.visibleErrors[ResumeField.EMAIL])
		assertFalse(viewModel.state.value.saved)
	}

	@Test
	fun `nonexistent resume or one from another user shows not found`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "from-another-user")
		advanceUntilIdle()

		assertTrue(viewModel.state.value.notFound)
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `experiences added to a new resume are saved with it`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addFilledExperience("Prefeitura de Hortolândia")

		viewModel.save()
		advanceUntilIdle()

		assertTrue(viewModel.state.value.saved)
		val saved = repository.experiences.getValue("new1").single()
		assertEquals("Prefeitura de Hortolândia", saved.data.organization)
		assertEquals(ExperienceType.INTERNSHIP, saved.data.type)
	}

	@Test
	fun `saved experiences open collapsed and new ones open expanded`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()

		viewModel.addExperience()

		assertEquals(listOf(false, false, true), viewModel.state.value.experiences.map { it.expanded })
		val first = viewModel.state.value.experiences.first()
		assertEquals("Desenvolvedor · IFSP · fev./2025 – atual", first.form.summary("atual"))
		viewModel.toggleExperience(first.key)
		assertTrue(viewModel.state.value.experiences.first().expanded)
	}

	@Test
	fun `does not add more than 20 experiences`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		repeat(21) { viewModel.addExperience() }

		assertEquals(20, viewModel.state.value.experiences.size)
		assertFalse(viewModel.state.value.canAddExperience)
	}

	@Test
	fun `an invalid card blocks the save and shows the error below its field`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		val key = viewModel.addFilledExperience("IFSP")

		viewModel.chooseExperienceEnd(key, LocalDate.of(2025, 2, 1))
		viewModel.changeExperience(key, ExperienceField.DESCRIPTION, "a".repeat(2001))

		val card = viewModel.state.value.experiences.single()
		assertEquals(UiText.Resource(R.string.experience_end_before_start), card.visibleErrors[ExperienceField.END_DATE])
		assertEquals(UiText.Resource(R.string.field_too_long, listOf(2000)), card.visibleErrors[ExperienceField.DESCRIPTION])
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `a new card shows all its errors once it is edited`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addExperience()
		val key = viewModel.state.value.experiences.single().key
		assertEquals(emptyMap<ExperienceField, UiText>(), viewModel.state.value.experiences.single().visibleErrors)

		viewModel.chooseExperienceType(key, ExperienceType.JOB)

		val card = viewModel.state.value.experiences.single()
		assertEquals(UiText.Resource(R.string.experience_organization_required), card.visibleErrors[ExperienceField.ORGANIZATION])
		assertEquals(UiText.Resource(R.string.experience_start_required), card.visibleErrors[ExperienceField.START_DATE])
	}

	@Test
	fun `server error goes to the field of the right card`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		viewModel.change(ResumeField.TITLE, "Novo título")
		repository.errorWithFields = NetworkError(
			ErrorReason.Server("A requisição tem dados inválidos."),
			status = 400,
			fields = mapOf("experiences[1].data.organization" to "Use no máximo 120 caracteres."),
		)

		viewModel.save()
		advanceUntilIdle()

		val cards = viewModel.state.value.experiences
		assertEquals(emptyMap<ExperienceField, UiText>(), cards[0].visibleErrors)
		assertEquals(UiText.Plain("Use no máximo 120 caracteres."), cards[1].visibleErrors[ExperienceField.ORGANIZATION])
		assertTrue(cards[1].expanded)
		assertEquals(null, viewModel.state.value.saveError)
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `removing a card and saving keeps the id of the others`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()

		viewModel.removeExperience(viewModel.state.value.experiences.first().key)
		viewModel.save()
		advanceUntilIdle()

		assertEquals(listOf("e2"), repository.experiences.getValue("c1").map { it.id })
	}

	@Test
	fun `knows when there are unsaved changes`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		assertFalse(viewModel.state.value.hasUnsavedChanges)

		val key = viewModel.state.value.experiences.first().key
		viewModel.changeExperience(key, ExperienceField.ROLE, "Monitor")
		assertTrue(viewModel.state.value.hasUnsavedChanges)

		viewModel.changeExperience(key, ExperienceField.ROLE, "Desenvolvedor")
		assertFalse(viewModel.state.value.hasUnsavedChanges)
	}

	@Test
	fun `a new resume has unsaved changes once something is typed`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		assertFalse(viewModel.state.value.hasUnsavedChanges)

		viewModel.addExperience()

		assertTrue(viewModel.state.value.hasUnsavedChanges)
	}

	@Test
	fun `opening the editor from an experience gap expands and focuses its card`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData()
		repository.experiences["c1"] = listOf(
			Experience("e1", sampleExperience("IFSP")),
			Experience("e2", sampleExperience("Prefeitura")),
		)
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1", focusedCardId = "e2")
		advanceUntilIdle()

		val state = viewModel.state.value
		assertEquals(listOf(false, true), state.experiences.map { it.expanded })
		assertEquals(state.experiences[1].key, state.focusedCardKey)
	}

	@Test
	fun `opening the editor from a gap focuses the card of any list`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData()
		repository.educations["c1"] = listOf(Education("f1", sampleEducation("ETEC")))
		repository.languages["c1"] = listOf(Language("l1", LanguageData("Inglês", LanguageLevel.BASIC)))
		repository.courses["c1"] = listOf(Course("k1", CourseData("Excel", null, null, null)))

		listOf("f1", "l1", "k1").forEach { id ->
			val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1", focusedCardId = id)
			advanceUntilIdle()

			val state = viewModel.state.value
			val focused = (state.educations.map { it.id to it.key } + state.languages.map { it.id to it.key } +
				state.courses.map { it.id to it.key }).toMap()
			assertEquals(focused[id], state.focusedCardKey)
		}
	}

	@Test
	fun `tapping a gap inside the editor expands and focuses the card once`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData()
		repository.experiences["c1"] = listOf(Experience("e1", sampleExperience("IFSP")))
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()

		viewModel.focusCard("e1")
		val card = viewModel.state.value.experiences.single()
		assertTrue(card.expanded)
		assertEquals(card.key, viewModel.state.value.focusedCardKey)

		viewModel.cardFocused()
		assertEquals(null, viewModel.state.value.focusedCardKey)
	}

	@Test
	fun `suggests common first job skills`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		val suggestions = viewModel.state.value.skillSuggestions

		assertEquals(SKILL_SUGGESTIONS, suggestions)
	}

	@Test
	fun `tapping a suggestion adds the skill and hides it`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		val suggestion = SKILL_SUGGESTIONS.first()

		viewModel.addSkill(suggestion)

		assertEquals(listOf(suggestion), viewModel.state.value.form.skills)
		assertFalse(suggestion in viewModel.state.value.skillSuggestions)
	}

	@Test
	fun `hides suggestions already added with another case`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData().copy(skills = listOf(SKILL_SUGGESTIONS.last().uppercase()))
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()

		assertFalse(SKILL_SUGGESTIONS.last() in viewModel.state.value.skillSuggestions)
		assertEquals(SKILL_SUGGESTIONS.size - 1, viewModel.state.value.skillSuggestions.size)
	}

	@Test
	fun `a suggestion still respects the skills limit`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		repeat(30) { viewModel.addSkill("Habilidade $it") }

		viewModel.addSkill(SKILL_SUGGESTIONS.first())

		assertEquals(30, viewModel.state.value.form.skills.size)
		assertEquals(UiText.Resource(R.string.skills_too_many, listOf(30)), viewModel.state.value.skillError)
	}

	@Test
	fun `the AI is available only on saved experiences without unsaved changes`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val saved = viewModel.state.value.experiences.first()
		assertTrue(viewModel.state.value.canImprove(saved))

		viewModel.change(ResumeField.OBJECTIVE, "Objetivo ainda não salvo")

		assertFalse(viewModel.state.value.canImprove(saved))
		assertEquals("Salve as alterações do currículo antes: a IA reescreve o texto salvo.", viewModel.state.value.improvementHint(saved))
	}

	@Test
	fun `a new experience cannot use the AI`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		viewModel.addExperience()

		assertFalse(viewModel.state.value.canImprove(viewModel.state.value.experiences.first()))
	}

	@Test
	fun `improving shows the progress and then the comparison with the saved text`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val key = viewModel.state.value.experiences[1].key
		analyses.statusResponses = ArrayDeque(listOf(analysisInProgress(), completedImprovement("Organizei os empréstimos.")))

		viewModel.improveExperience(key)
		assertEquals(ImprovementUiState.Processing(key), viewModel.state.value.improvement)
		advanceUntilIdle()

		assertEquals(listOf("c1" to "e2"), analyses.requests)
		assertEquals(
			ImprovementUiState.Suggested(key, sampleExperience().description!!, "Organizei os empréstimos."),
			viewModel.state.value.improvement,
		)
	}

	@Test
	fun `accepting copies the suggestion to the card without saving`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val key = viewModel.state.value.experiences.first().key
		analyses.statusResponses = ArrayDeque(listOf(completedImprovement("Organizei os empréstimos.")))
		viewModel.improveExperience(key)
		advanceUntilIdle()

		viewModel.acceptImprovement()

		val card = viewModel.state.value.experiences.first()
		assertEquals("Organizei os empréstimos.", card.form.value(ExperienceField.DESCRIPTION))
		assertEquals(ImprovementUiState.Idle, viewModel.state.value.improvement)
		assertTrue(viewModel.state.value.hasUnsavedChanges)
		assertEquals(sampleExperience().description, repository.experiences.getValue("c1").first().data.description)
	}

	@Test
	fun `discarding keeps the text of the card`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val key = viewModel.state.value.experiences.first().key
		analyses.statusResponses = ArrayDeque(listOf(completedImprovement("Organizei os empréstimos.")))
		viewModel.improveExperience(key)
		advanceUntilIdle()

		viewModel.discardImprovement()

		assertEquals(sampleExperience().description, viewModel.state.value.experiences.first().form.value(ExperienceField.DESCRIPTION))
		assertEquals(ImprovementUiState.Idle, viewModel.state.value.improvement)
		assertFalse(viewModel.state.value.hasUnsavedChanges)
	}

	@Test
	fun `an AI error shows the message on the card`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val key = viewModel.state.value.experiences.first().key
		analyses.statusResponses = ArrayDeque(listOf(failedAnalysis("A IA não respondeu no formato esperado. Tente de novo.")))

		viewModel.improveExperience(key)
		advanceUntilIdle()

		assertEquals(
			ImprovementUiState.Failed(key, UiText.Plain("A IA não respondeu no formato esperado. Tente de novo.")),
			viewModel.state.value.improvement,
		)
	}

	@Test
	fun `removing the card while the AI works drops the suggestion`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val key = viewModel.state.value.experiences.first().key
		analyses.statusResponses = ArrayDeque(listOf(analysisInProgress(), completedImprovement("Organizei os empréstimos.")))
		viewModel.improveExperience(key)

		viewModel.removeExperience(key)
		advanceUntilIdle()

		assertEquals(ImprovementUiState.Idle, viewModel.state.value.improvement)
	}

	@Test
	fun `the comparison shows the text the card has when the suggestion arrives`() = runTest(mainRule.dispatcher) {
		val viewModel = loadedWithTwoExperiences()
		advanceUntilIdle()
		val key = viewModel.state.value.experiences.first().key
		analyses.statusResponses = ArrayDeque(listOf(analysisInProgress(), completedImprovement("Organizei os empréstimos.")))
		viewModel.improveExperience(key)

		viewModel.changeExperience(key, ExperienceField.DESCRIPTION, "Texto digitado enquanto a IA trabalhava")
		advanceUntilIdle()

		val suggested = viewModel.state.value.improvement as ImprovementUiState.Suggested
		assertEquals("Texto digitado enquanto a IA trabalhava", suggested.original)
	}

	private fun ResumeEditorViewModel.addFilledEducation(institution: String): Int {
		addEducation()
		val key = state.value.educations.last().key
		changeEducation(key, EducationField.INSTITUTION, institution)
		changeEducation(key, EducationField.COURSE, "Informática")
		chooseEducationLevel(key, EducationLevel.TECHNICAL)
		return key
	}

	@Test
	fun `the education cards are saved together with the resume`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addFilledEducation("ETEC")
		val key = viewModel.addFilledEducation("Fatec")
		viewModel.chooseEducationEnd(key, LocalDate.of(2027, 12, 1))

		viewModel.save()
		advanceUntilIdle()

		val saved = repository.educations.getValue("new1").map { it.data }
		assertEquals(listOf("ETEC", "Fatec"), saved.map { it.institution })
		assertEquals("2027-12-01", saved[1].endDate)
		assertEquals(null, saved[1].startDate)
	}

	@Test
	fun `a saved education keeps its id and shows the changes as unsaved`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData()
		repository.educations["c1"] = listOf(Education("f1", sampleEducation("ETEC")))
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()
		val key = viewModel.state.value.educations.single().key
		assertFalse(viewModel.state.value.hasUnsavedChanges)

		viewModel.changeEducation(key, EducationField.COURSE, "Desenvolvimento de Sistemas")
		assertTrue(viewModel.state.value.hasUnsavedChanges)
		viewModel.save()
		advanceUntilIdle()

		val saved = repository.educations.getValue("c1").single()
		assertEquals("f1", saved.id)
		assertEquals("Desenvolvimento de Sistemas", saved.data.course)
	}

	@Test
	fun `an incomplete education shows its errors and blocks the save`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addEducation()
		assertFalse(viewModel.state.value.canSave)
		assertEquals(emptyMap<EducationField, String>(), viewModel.state.value.educations.single().visibleErrors)

		viewModel.save()

		assertEquals(
			mapOf(
				EducationField.INSTITUTION to "Informe a instituição.",
				EducationField.COURSE to "Informe o curso ou a área.",
				EducationField.LEVEL to "Escolha o nível da formação.",
			),
			viewModel.state.value.educations.single().visibleErrors,
		)
	}

	@Test
	fun `the end of the education cannot come before the start`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		val key = viewModel.addFilledEducation("ETEC")

		viewModel.chooseEducationStart(key, LocalDate.of(2025, 2, 1))
		viewModel.chooseEducationEnd(key, LocalDate.of(2024, 12, 1))

		assertEquals(
			"A data de fim não pode ser anterior à de início.",
			viewModel.state.value.educations.single().visibleErrors[EducationField.END_DATE],
		)
	}

	@Test
	fun `the add education button stops at the limit`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		repeat(EDUCATIONS_LIMIT + 2) { viewModel.addEducation() }

		assertEquals(EDUCATIONS_LIMIT, viewModel.state.value.educations.size)
		assertFalse(viewModel.state.value.canAddEducation)
	}

	@Test
	fun `removing an education takes its card out`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		val etec = viewModel.addFilledEducation("ETEC")
		viewModel.addFilledEducation("Fatec")

		viewModel.removeEducation(etec)

		assertEquals(listOf("Fatec"), viewModel.state.value.educations.map { it.form.value(EducationField.INSTITUTION) })
	}

	@Test
	fun `server errors of an education go to the right card`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addFilledEducation("ETEC")
		viewModel.addFilledEducation("Fatec")
		repository.errorWithFields = NetworkError(
			ErrorReason.Server("Dados inválidos."),
			status = 400,
			fields = mapOf("educations[1].data.course" to "Use no máximo 120 caracteres."),
		)

		viewModel.save()
		advanceUntilIdle()

		val cards = viewModel.state.value.educations
		assertEquals(emptyMap<EducationField, String>(), cards[0].serverErrors)
		assertEquals(mapOf(EducationField.COURSE to "Use no máximo 120 caracteres."), cards[1].serverErrors)
		assertFalse(viewModel.state.value.canSave)
	}

	private fun ResumeEditorViewModel.addFilledLanguage(name: String, level: LanguageLevel = LanguageLevel.BASIC): Int {
		addLanguage()
		val key = state.value.languages.last().key
		changeLanguageName(key, name)
		chooseLanguageLevel(key, level)
		return key
	}

	@Test
	fun `the language cards are saved together with the resume`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addFilledLanguage(" Inglês ", LanguageLevel.INTERMEDIATE)
		viewModel.addFilledLanguage("Espanhol")

		viewModel.save()
		advanceUntilIdle()

		assertEquals(
			listOf(LanguageData("Inglês", LanguageLevel.INTERMEDIATE), LanguageData("Espanhol", LanguageLevel.BASIC)),
			repository.languages.getValue("new1").map { it.data },
		)
	}

	@Test
	fun `a saved language keeps its id and shows the changes as unsaved`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData()
		repository.languages["c1"] = listOf(Language("l1", LanguageData("Inglês", LanguageLevel.BASIC)))
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()
		val key = viewModel.state.value.languages.single().key
		assertFalse(viewModel.state.value.hasUnsavedChanges)

		viewModel.chooseLanguageLevel(key, LanguageLevel.ADVANCED)
		assertTrue(viewModel.state.value.hasUnsavedChanges)
		viewModel.save()
		advanceUntilIdle()

		assertEquals(Language("l1", LanguageData("Inglês", LanguageLevel.ADVANCED)), repository.languages.getValue("c1").single())
	}

	@Test
	fun `an incomplete language shows its errors and blocks the save`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addLanguage()
		assertFalse(viewModel.state.value.canSave)
		assertEquals(emptyMap<LanguageField, String>(), viewModel.state.value.languages.single().visibleErrors)

		viewModel.save()

		assertEquals(
			mapOf(
				LanguageField.NAME to "Informe o idioma.",
				LanguageField.LEVEL to "Escolha o nível do idioma.",
			),
			viewModel.state.value.languages.single().visibleErrors,
		)
	}

	@Test
	fun `a language name longer than the limit shows an error`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		viewModel.addFilledLanguage("a".repeat(121))

		assertEquals(
			"Use no máximo 120 caracteres.",
			viewModel.state.value.languages.single().visibleErrors[LanguageField.NAME],
		)
	}

	@Test
	fun `the add language button stops at the limit`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		repeat(LANGUAGES_LIMIT + 2) { viewModel.addLanguage() }

		assertEquals(LANGUAGES_LIMIT, viewModel.state.value.languages.size)
		assertFalse(viewModel.state.value.canAddLanguage)
	}

	@Test
	fun `removing a language takes its card out`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		val english = viewModel.addFilledLanguage("Inglês")
		viewModel.addFilledLanguage("Espanhol")

		viewModel.removeLanguage(english)

		assertEquals(listOf("Espanhol"), viewModel.state.value.languages.map { it.form.name })
	}

	@Test
	fun `server errors of a language go to the right card`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addFilledLanguage("Inglês")
		viewModel.addFilledLanguage("Espanhol")
		repository.errorWithFields = NetworkError(
			ErrorReason.Server("Dados inválidos."),
			status = 400,
			fields = mapOf("languages[1].data.name" to "Use no máximo 120 caracteres."),
		)

		viewModel.save()
		advanceUntilIdle()

		val cards = viewModel.state.value.languages
		assertEquals(emptyMap<LanguageField, String>(), cards[0].serverErrors)
		assertEquals(mapOf(LanguageField.NAME to "Use no máximo 120 caracteres."), cards[1].serverErrors)
		assertFalse(viewModel.state.value.canSave)
	}

	private fun ResumeEditorViewModel.addFilledCourse(name: String): Int {
		addCourse()
		val key = state.value.courses.last().key
		changeCourse(key, CourseField.NAME, name)
		return key
	}

	@Test
	fun `the course cards are saved together with the resume`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		val excel = viewModel.addFilledCourse(" Excel básico ")
		viewModel.changeCourse(excel, CourseField.INSTITUTION, "Fundação Bradesco")
		viewModel.changeCourse(excel, CourseField.YEAR, "2024")
		viewModel.changeCourse(excel, CourseField.HOURS, " 20 ")
		viewModel.addFilledCourse("Primeiros socorros")

		viewModel.save()
		advanceUntilIdle()

		assertEquals(
			listOf(
				CourseData("Excel básico", "Fundação Bradesco", 2024, 20),
				CourseData("Primeiros socorros", null, null, null),
			),
			repository.courses.getValue("new1").map { it.data },
		)
	}

	@Test
	fun `a saved course keeps its id and shows the changes as unsaved`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData()
		repository.courses["c1"] = listOf(Course("c1", CourseData("Excel", null, 2024, 20)))
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()
		val key = viewModel.state.value.courses.single().key
		assertFalse(viewModel.state.value.hasUnsavedChanges)

		viewModel.changeCourse(key, CourseField.HOURS, "40")
		assertTrue(viewModel.state.value.hasUnsavedChanges)
		viewModel.save()
		advanceUntilIdle()

		assertEquals(Course("c1", CourseData("Excel", null, 2024, 40)), repository.courses.getValue("c1").single())
	}

	@Test
	fun `an incomplete course shows its errors and blocks the save`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addCourse()
		assertFalse(viewModel.state.value.canSave)
		assertEquals(emptyMap<CourseField, String>(), viewModel.state.value.courses.single().visibleErrors)

		viewModel.save()

		assertEquals(
			mapOf(CourseField.NAME to "Informe o nome do curso."),
			viewModel.state.value.courses.single().visibleErrors,
		)
	}

	@Test
	fun `the year and the hours of a course are validated`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		val key = viewModel.addFilledCourse("Excel")

		viewModel.changeCourse(key, CourseField.YEAR, "1949")
		viewModel.changeCourse(key, CourseField.HOURS, "0")
		assertEquals(
			mapOf(
				CourseField.YEAR to "Informe um ano a partir de 1950.",
				CourseField.HOURS to "A carga horária deve ser maior que zero.",
			),
			viewModel.state.value.courses.single().visibleErrors,
		)

		viewModel.changeCourse(key, CourseField.YEAR, "2027")
		viewModel.changeCourse(key, CourseField.HOURS, "abc")
		assertEquals(
			mapOf(CourseField.HOURS to "A carga horária deve ser maior que zero."),
			viewModel.state.value.courses.single().visibleErrors,
		)
	}

	@Test
	fun `the add course button stops at the limit`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)

		repeat(COURSES_LIMIT + 2) { viewModel.addCourse() }

		assertEquals(COURSES_LIMIT, viewModel.state.value.courses.size)
		assertFalse(viewModel.state.value.canAddCourse)
	}

	@Test
	fun `removing a course takes its card out`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		val excel = viewModel.addFilledCourse("Excel")
		viewModel.addFilledCourse("Word")

		viewModel.removeCourse(excel)

		assertEquals(listOf("Word"), viewModel.state.value.courses.map { it.form.value(CourseField.NAME) })
	}

	@Test
	fun `server errors of a course go to the right card`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()
		viewModel.addFilledCourse("Excel")
		viewModel.addFilledCourse("Word")
		repository.errorWithFields = NetworkError(
			ErrorReason.Server("Dados inválidos."),
			status = 400,
			fields = mapOf("courses[1].data.year" to "Informe um ano a partir de 1950."),
		)

		viewModel.save()
		advanceUntilIdle()

		val cards = viewModel.state.value.courses
		assertEquals(emptyMap<CourseField, String>(), cards[0].serverErrors)
		assertEquals(mapOf(CourseField.YEAR to "Informe um ano a partir de 1950."), cards[1].serverErrors)
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `marking no formal experience is saved with the resume`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.fillRequired()

		viewModel.markNoFormalExperience(true)
		assertFalse(viewModel.state.value.showsExperiences)
		viewModel.save()
		advanceUntilIdle()

		assertTrue(repository.resumes.getValue("new1").noFormalExperience)
	}

	@Test
	fun `adding an experience unmarks no formal experience`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData().copy(noFormalExperience = true)
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()
		assertTrue(viewModel.state.value.form.noFormalExperience)

		viewModel.addExperience()

		assertFalse(viewModel.state.value.form.noFormalExperience)
		assertTrue(viewModel.state.value.showsExperiences)
		assertEquals(1, viewModel.state.value.experiences.size)
		assertTrue(viewModel.state.value.hasUnsavedChanges)
	}

	@Test
	fun `no formal experience can only be marked while there are no experiences`() {
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = null)
		viewModel.addFilledExperience("Loja")
		assertFalse(viewModel.state.value.canMarkNoFormalExperience)

		viewModel.markNoFormalExperience(true)

		assertFalse(viewModel.state.value.form.noFormalExperience)
	}

	@Test
	fun `unmarking no formal experience shows the change as unsaved`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData().copy(noFormalExperience = true)
		val viewModel = ResumeEditorViewModel(repository, analyses, resumeId = "c1")
		advanceUntilIdle()
		assertFalse(viewModel.state.value.hasUnsavedChanges)

		viewModel.markNoFormalExperience(false)

		assertFalse(viewModel.state.value.form.noFormalExperience)
		assertTrue(viewModel.state.value.hasUnsavedChanges)
	}
}
