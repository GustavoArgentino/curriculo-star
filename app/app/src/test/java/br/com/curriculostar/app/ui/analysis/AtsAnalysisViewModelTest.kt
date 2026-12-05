package br.com.curriculostar.app.ui.analysis

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.analysis.AI_TIMED_OUT
import br.com.curriculostar.app.testutil.FakeAnalysisRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.atsResult
import br.com.curriculostar.app.testutil.completedScore
import br.com.curriculostar.app.testutil.failedScore
import br.com.curriculostar.app.testutil.scoreInProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AtsAnalysisViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val analyses = FakeAnalysisRepository()

	@Test
	fun `opening shows the latest completed analysis without calling the AI`() = runTest(mainRule.dispatcher) {
		analyses.latestCompleted = completedScore(atsResult(finalScore = 72))

		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()

		val ready = viewModel.state.value as AtsAnalysisUiState.Ready
		assertEquals(72, ready.result.scores.finalScore)
		assertTrue(analyses.scoreRequests.isEmpty())
	}

	@Test
	fun `without a previous analysis invites to analyze`() = runTest(mainRule.dispatcher) {
		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()

		assertEquals(AtsAnalysisUiState.NoAnalysis, viewModel.state.value)
	}

	@Test
	fun `analyze shows loading and then the result`() = runTest(mainRule.dispatcher) {
		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()
		analyses.statusResponses = ArrayDeque(listOf(scoreInProgress(), completedScore()))

		viewModel.analyze()
		assertEquals(AtsAnalysisUiState.Analyzing, viewModel.state.value)
		advanceUntilIdle()

		assertEquals(listOf("c1"), analyses.scoreRequests)
		val ready = viewModel.state.value as AtsAnalysisUiState.Ready
		assertEquals("Estagiária de TI", ready.result.extracted.targetRole)
		assertEquals(50, ready.result.scores.ats)
	}

	@Test
	fun `AI error becomes a message with retry`() = runTest(mainRule.dispatcher) {
		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()
		analyses.statusResponses = ArrayDeque(listOf(failedScore("A IA está desligada.")))

		viewModel.analyze()
		advanceUntilIdle()

		assertEquals(AtsAnalysisUiState.Failed("A IA está desligada."), viewModel.state.value)

		analyses.statusResponses = ArrayDeque(listOf(completedScore()))
		viewModel.analyze()
		advanceUntilIdle()
		assertTrue(viewModel.state.value is AtsAnalysisUiState.Ready)
	}

	@Test
	fun `network failure requesting the analysis becomes a message`() = runTest(mainRule.dispatcher) {
		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()
		analyses.requestFailure = NetworkError("Não foi possível conectar ao servidor.")

		viewModel.analyze()
		advanceUntilIdle()

		assertEquals(AtsAnalysisUiState.Failed("Não foi possível conectar ao servidor."), viewModel.state.value)
	}

	@Test
	fun `gives up after three minutes waiting for the AI`() = runTest(mainRule.dispatcher) {
		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()
		analyses.statusResponses = ArrayDeque(List(200) { scoreInProgress() })

		viewModel.analyze()
		advanceTimeBy(181_000)
		advanceUntilIdle()

		assertEquals(AtsAnalysisUiState.Failed(AI_TIMED_OUT), viewModel.state.value)
	}

	@Test
	fun `failure fetching the latest analysis shows the error`() = runTest(mainRule.dispatcher) {
		analyses.latestFetchFailure = NetworkError("Não foi possível conectar ao servidor.")

		val viewModel = AtsAnalysisViewModel(analyses, resumeId = "c1")
		advanceUntilIdle()

		assertEquals(
			AtsAnalysisUiState.Failed("Não foi possível conectar ao servidor.", onOpen = true),
			viewModel.state.value,
		)

		analyses.latestFetchFailure = null
		analyses.latestCompleted = completedScore()
		viewModel.retry()
		advanceUntilIdle()

		assertTrue(viewModel.state.value is AtsAnalysisUiState.Ready)
		assertTrue(analyses.scoreRequests.isEmpty())
	}
}
