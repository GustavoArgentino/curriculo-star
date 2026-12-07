package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import br.com.curriculostar.app.testutil.FakeResumeRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleData
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ResumesViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val repository = FakeResumeRepository()

	@Test
	fun `loads the resume list`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData("Estágio em TI")
		val viewModel = ResumesViewModel(repository)

		viewModel.load()
		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()

		assertEquals(
			UiState.Success(listOf(ResumeSummary("c1", "Estágio em TI", "2026-12-01T12:00:00Z"))),
			viewModel.state.value,
		)
	}

	@Test
	fun `shows empty when the user has no resumes yet`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumesViewModel(repository)

		viewModel.load()
		advanceUntilIdle()

		assertEquals(UiState.Empty, viewModel.state.value)
	}

	@Test
	fun `shows the error when the list does not load`() = runTest(mainRule.dispatcher) {
		repository.failure = ErrorReason.NoConnection
		val viewModel = ResumesViewModel(repository)

		viewModel.load()
		advanceUntilIdle()

		assertEquals(UiState.Error(UiText.Resource(R.string.error_no_connection)), viewModel.state.value)
	}

	@Test
	fun `delete removes the resume and refreshes the list`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData("Estágio em TI")
		repository.resumes["c2"] = sampleData("Atendimento")
		val viewModel = ResumesViewModel(repository)
		viewModel.load()
		advanceUntilIdle()

		viewModel.delete("c1")
		advanceUntilIdle()

		assertEquals(
			UiState.Success(listOf(ResumeSummary("c2", "Atendimento", "2026-12-01T12:00:00Z"))),
			viewModel.state.value,
		)
		assertNull(viewModel.notice.value)
	}

	@Test
	fun `warns when deletion fails and keeps the list`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData("Estágio em TI")
		val viewModel = ResumesViewModel(repository)
		viewModel.load()
		advanceUntilIdle()

		repository.failure = ErrorReason.NoConnection
		viewModel.delete("c1")
		advanceUntilIdle()

		assertEquals(UiText.Resource(R.string.error_no_connection), viewModel.notice.value)
		assertEquals(
			UiState.Success(listOf(ResumeSummary("c1", "Estágio em TI", "2026-12-01T12:00:00Z"))),
			viewModel.state.value,
		)
	}

	@Test
	fun `duplicate shows progress and adds the copy to the list`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData("Estágio em TI")
		val viewModel = ResumesViewModel(repository)
		viewModel.load()
		advanceUntilIdle()

		viewModel.duplicate("c1")
		assertEquals("c1", viewModel.duplicating.value)
		advanceUntilIdle()

		assertNull(viewModel.duplicating.value)
		val titles = (viewModel.state.value as UiState.Success).data.map { it.title }
		assertEquals(listOf("Estágio em TI", "Estágio em TI (cópia)"), titles)
	}

	@Test
	fun `warns when duplication fails`() = runTest(mainRule.dispatcher) {
		repository.resumes["c1"] = sampleData("Estágio em TI")
		val viewModel = ResumesViewModel(repository)
		viewModel.load()
		advanceUntilIdle()

		repository.failure = ErrorReason.Server("O recurso não foi encontrado.")
		viewModel.duplicate("c1")
		advanceUntilIdle()

		assertNull(viewModel.duplicating.value)
		assertEquals(UiText.Plain("O recurso não foi encontrado."), viewModel.notice.value)
	}
}
