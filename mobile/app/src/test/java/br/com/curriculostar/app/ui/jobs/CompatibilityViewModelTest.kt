package br.com.curriculostar.app.ui.jobs

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.analysis.dto.Analysis
import br.com.curriculostar.app.data.analysis.dto.AnalysisStatus
import br.com.curriculostar.app.data.analysis.dto.CompatibilityResult
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import br.com.curriculostar.app.testutil.FakeAnalysisRepository
import br.com.curriculostar.app.testutil.FakePreferences
import br.com.curriculostar.app.testutil.FakeResumeRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.completedCompatibility
import br.com.curriculostar.app.testutil.sampleData
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompatibilityViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val analyses = FakeAnalysisRepository()
	private val resumes = FakeResumeRepository()
	private val preferences = FakePreferences()

	private fun create() = CompatibilityViewModel(analyses, resumes, preferences, "v1")

	private fun summary(id: String, title: String) = ResumeSummary(id, title, "2026-12-01T12:00:00Z")

	private val result = CompatibilityResult(72, listOf("Mesma área"), listOf("Falta React"))

	@Test
	fun `without resumes the calculation is unavailable`() = runTest(mainRule.dispatcher) {
		val viewModel = create()
		advanceUntilIdle()

		assertEquals(CompatibilityUiState.NoResume, viewModel.state.value)

		viewModel.calculate()
		advanceUntilIdle()
		assertTrue(analyses.compatibilityRequests.isEmpty())
	}

	@Test
	fun `reopening shows the latest compatibility without calling the AI`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		resumes.resumes["c2"] = sampleData("Estágio em TI")
		preferences.selected = "c2"
		analyses.completedCompatibilities["c2" to "v1"] = completedCompatibility(72)

		val viewModel = create()
		advanceUntilIdle()

		assertEquals(CompatibilityUiState.Ready(summary("c2", "Estágio em TI"), result), viewModel.state.value)
		assertTrue(analyses.compatibilityRequests.isEmpty())
	}

	@Test
	fun `without a previous calculation uses the chosen resume and calculates`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		val viewModel = create()
		advanceUntilIdle()
		assertEquals(CompatibilityUiState.NoCalculation(summary("c1", "Auxiliar administrativo")), viewModel.state.value)

		analyses.statusResponses.add(completedCompatibility(72))
		viewModel.calculate()
		assertEquals(CompatibilityUiState.Calculating(summary("c1", "Auxiliar administrativo")), viewModel.state.value)
		advanceUntilIdle()

		assertEquals(listOf("c1" to "v1"), analyses.compatibilityRequests)
		assertEquals(CompatibilityUiState.Ready(summary("c1", "Auxiliar administrativo"), result), viewModel.state.value)
	}

	@Test
	fun `AI error shows the message and retry calculates again`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		val viewModel = create()
		advanceUntilIdle()

		analyses.statusResponses.add(
			Analysis(id = "c1", type = "COMPATIBILITY", status = AnalysisStatus.ERROR, error = "A IA não respondeu."),
		)
		viewModel.calculate()
		advanceUntilIdle()
		assertEquals(
			CompatibilityUiState.Failed(summary("c1", "Auxiliar administrativo"), UiText.Plain("A IA não respondeu.")),
			viewModel.state.value,
		)

		analyses.statusResponses.add(completedCompatibility(72))
		viewModel.retry()
		advanceUntilIdle()

		assertEquals(2, analyses.compatibilityRequests.size)
		assertTrue(viewModel.state.value is CompatibilityUiState.Ready)
	}

	@Test
	fun `failure on open allows retry`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		analyses.latestFetchFailure = NetworkError(ErrorReason.NoConnection)
		val viewModel = create()
		advanceUntilIdle()
		assertTrue(viewModel.state.value is CompatibilityUiState.Failed)

		analyses.latestFetchFailure = null
		viewModel.retry()
		advanceUntilIdle()

		assertEquals(CompatibilityUiState.NoCalculation(summary("c1", "Auxiliar administrativo")), viewModel.state.value)
		assertTrue(analyses.compatibilityRequests.isEmpty())
	}

	@Test
	fun `reopening with a calculation in progress follows it without requesting another`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		analyses.completedCompatibilities["c1" to "v1"] =
			Analysis(id = "c1", type = "COMPATIBILITY", status = AnalysisStatus.PROCESSING)
		analyses.statusResponses.add(completedCompatibility(72))

		val viewModel = create()
		advanceUntilIdle()

		assertEquals(CompatibilityUiState.Ready(summary("c1", "Auxiliar administrativo"), result), viewModel.state.value)
		assertTrue(analyses.compatibilityRequests.isEmpty())
	}
}
