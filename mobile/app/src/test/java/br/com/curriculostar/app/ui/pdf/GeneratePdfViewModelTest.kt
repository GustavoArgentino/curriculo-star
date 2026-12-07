package br.com.curriculostar.app.ui.pdf

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.gap.dto.Gap
import br.com.curriculostar.app.testutil.FakeExperienceRepository
import br.com.curriculostar.app.testutil.FakePdfRepository
import br.com.curriculostar.app.testutil.FakeResumeRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleData
import br.com.curriculostar.app.testutil.sampleExperience
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GeneratePdfViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val resumes = FakeResumeRepository()
	private val experiences = FakeExperienceRepository()
	private val pdfs = FakePdfRepository()
	private val viewModel = GeneratePdfViewModel(resumes, experiences, pdfs)

	@Test
	fun `generates the pdf when there are no gaps`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Estágio em TI")
		experiences.experiences["e1"] = "c1" to sampleExperience("IFSP")

		viewModel.generate("c1")
		assertEquals(GeneratePdfUiState.Generating, viewModel.state.value)
		advanceUntilIdle()

		val ready = viewModel.state.value as GeneratePdfUiState.Ready
		assertEquals("Curriculo - Ana Souza - Estágio em TI.pdf", ready.file.name)
		assertEquals(listOf("c1"), pdfs.requests)
	}

	@Test
	fun `gaps block the pdf and say where to complete`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Estágio em TI").copy(objective = "Atuar em [qual área?]")
		experiences.experiences["e1"] = "c1" to sampleExperience("IFSP").copy(result = "Com isso, [qual foi o efeito?]")

		viewModel.generate("c1")
		advanceUntilIdle()

		val withGaps = viewModel.state.value as GeneratePdfUiState.WithGaps
		assertEquals(
			listOf(
				Gap(where = "Currículo", experienceId = null, field = "Objetivo", excerpt = "[qual área?]"),
				Gap(where = "Desenvolvedor — IFSP", experienceId = "e1", field = "Resultado", excerpt = "[qual foi o efeito?]"),
			),
			withGaps.gaps,
		)
		assertEquals("c1", withGaps.resumeId)
		assertTrue(pdfs.requests.isEmpty())
	}

	@Test
	fun `gaps reported by the server also block`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Estágio em TI")
		val fromServer = Gap(where = "Caixa — Mercado", experienceId = "e9", field = "Ação", excerpt = "[o quê?]")
		pdfs.failure = NetworkError(ErrorReason.Server("Complete as lacunas."), status = 422, gaps = listOf(fromServer))

		viewModel.generate("c1")
		advanceUntilIdle()

		assertEquals(GeneratePdfUiState.WithGaps("c1", listOf(fromServer)), viewModel.state.value)
	}

	@Test
	fun `shows the error when the pdf is not generated`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Estágio em TI")
		pdfs.failure = NetworkError(ErrorReason.NoConnection)

		viewModel.generate("c1")
		advanceUntilIdle()

		assertEquals(GeneratePdfUiState.Error(UiText.Resource(R.string.error_no_connection)), viewModel.state.value)
	}

	@Test
	fun `returns to the initial state after delivering the file`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Estágio em TI")
		viewModel.generate("c1")
		advanceUntilIdle()

		viewModel.complete()

		assertEquals(GeneratePdfUiState.Idle, viewModel.state.value)
	}
}
