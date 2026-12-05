package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.R
import br.com.curriculostar.app.testutil.FakeAnalysisRepository
import br.com.curriculostar.app.testutil.FakeExperienceRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.analysisInProgress
import br.com.curriculostar.app.testutil.completedAnalysis
import br.com.curriculostar.app.testutil.failedAnalysis
import br.com.curriculostar.app.testutil.sampleExperience
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AiImprovementViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val experiences = FakeExperienceRepository()
	private val analyses = FakeAnalysisRepository()

	private val suggestion = completedAnalysis(
		situation = "Situação reescrita",
		task = "Tarefa reescrita",
		action = "Ação reescrita",
		result = "Reduzi o tempo de empréstimo em [quanto?]",
	)

	private fun TestScope.savedExperience(): ExperienceEditorViewModel {
		experiences.experiences["e1"] = "c1" to sampleExperience("IFSP")
		val viewModel = ExperienceEditorViewModel(experiences, analyses, resumeId = "c1", experienceId = "e1")
		advanceUntilIdle()
		return viewModel
	}

	@Test
	fun `new experience cannot use the AI before being saved`() {
		val viewModel = ExperienceEditorViewModel(experiences, analyses, resumeId = "c1", experienceId = null)

		assertFalse(viewModel.state.value.canImproveWithAi)
	}

	@Test
	fun `unsaved changes block the AI until saved`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		assertTrue(viewModel.state.value.canImproveWithAi)

		viewModel.change(ExperienceField.ACTION, "Texto novo ainda não salvo")

		assertFalse(viewModel.state.value.canImproveWithAi)
	}

	@Test
	fun `shows loading while the AI works and then the suggestion`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.statusResponses = ArrayDeque(listOf(analysisInProgress(), analysisInProgress(), suggestion))

		viewModel.improveWithAi()
		assertEquals(ImprovementUiState.Processing, viewModel.state.value.improvement)
		advanceUntilIdle()

		assertEquals(listOf("c1" to "e1"), analyses.requests)
		val suggested = viewModel.state.value.improvement as ImprovementUiState.Suggested
		assertEquals("Ação reescrita", suggested.suggestion.action)
		assertEquals(emptySet<ExperienceField>(), suggested.accepted)
	}

	@Test
	fun `accepting one field applies only that field to the form`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.statusResponses = ArrayDeque(listOf(suggestion))
		viewModel.improveWithAi()
		advanceUntilIdle()

		viewModel.acceptSuggestion(ExperienceField.ACTION)

		val form = viewModel.state.value.form
		assertEquals("Ação reescrita", form.value(ExperienceField.ACTION))
		assertEquals(sampleExperience("IFSP").situation, form.value(ExperienceField.SITUATION))
		assertEquals(setOf(ExperienceField.ACTION), (viewModel.state.value.improvement as ImprovementUiState.Suggested).accepted)
	}

	@Test
	fun `accept all applies the four fields and discard changes nothing`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.statusResponses = ArrayDeque(listOf(suggestion))
		viewModel.improveWithAi()
		advanceUntilIdle()
		val before = viewModel.state.value.form

		viewModel.discardSuggestion()
		assertEquals(before, viewModel.state.value.form)
		assertEquals(ImprovementUiState.Ready, viewModel.state.value.improvement)

		analyses.statusResponses = ArrayDeque(listOf(suggestion))
		viewModel.improveWithAi()
		advanceUntilIdle()
		viewModel.acceptAll()

		val form = viewModel.state.value.form
		assertEquals("Situação reescrita", form.value(ExperienceField.SITUATION))
		assertEquals("Tarefa reescrita", form.value(ExperienceField.TASK))
		assertEquals("Ação reescrita", form.value(ExperienceField.ACTION))
		assertEquals("Reduzi o tempo de empréstimo em [quanto?]", form.value(ExperienceField.RESULT))
	}

	@Test
	fun `shows the AI error with the server message`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.statusResponses = ArrayDeque(listOf(failedAnalysis("A IA local não está respondendo.")))

		viewModel.improveWithAi()
		advanceUntilIdle()

		assertEquals(ImprovementUiState.Failed(UiText.Plain("A IA local não está respondendo.")), viewModel.state.value.improvement)
	}

	@Test
	fun `gives up after 3 minutes without a response`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.statusResponses = ArrayDeque(List(200) { analysisInProgress() })

		viewModel.improveWithAi()
		advanceTimeBy(179_000)
		assertEquals(ImprovementUiState.Processing, viewModel.state.value.improvement)
		advanceTimeBy(3_000)

		assertEquals(
			ImprovementUiState.Failed(UiText.Resource(R.string.error_ai_timed_out)),
			viewModel.state.value.improvement,
		)
	}

	@Test
	fun `discard undoes the fields already accepted`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.statusResponses = ArrayDeque(listOf(suggestion))
		viewModel.improveWithAi()
		advanceUntilIdle()
		val before = viewModel.state.value.form

		viewModel.acceptSuggestion(ExperienceField.ACTION)
		viewModel.discardSuggestion()

		assertEquals(before, viewModel.state.value.form)
		assertEquals(ImprovementUiState.Ready, viewModel.state.value.improvement)
	}

	@Test
	fun `a single network failure while polling the status does not stop the wait`() = runTest(mainRule.dispatcher) {
		val viewModel = savedExperience()
		analyses.searchFailures = 1
		analyses.statusResponses = ArrayDeque(listOf(analysisInProgress(), suggestion))

		viewModel.improveWithAi()
		advanceUntilIdle()

		assertTrue(viewModel.state.value.improvement is ImprovementUiState.Suggested)
	}
}
