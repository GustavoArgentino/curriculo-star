package br.com.curriculostar.app.ui.jobs

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.testutil.FakeJobRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleJob
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JobDetailViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val jobs = FakeJobRepository()

	@Test
	fun `loads the job detail`() = runTest(mainRule.dispatcher) {
		jobs.jobs["v1"] = sampleJob("v1")

		val viewModel = JobDetailViewModel(jobs, "v1")
		advanceUntilIdle()

		assertEquals(UiState.Success(sampleJob("v1")), viewModel.state.value)
	}

	@Test
	fun `the detail brings the full job description`() = runTest(mainRule.dispatcher) {
		jobs.jobs["v1"] = sampleJob("v1")

		val viewModel = JobDetailViewModel(jobs, "v1")
		advanceUntilIdle()

		val job = (viewModel.state.value as UiState.Success).data
		assertEquals("Vaga para estudante de TI.\n\nRequisitos: Kotlin e Git.", job.description)
	}

	@Test
	fun `load failure shows the error and allows retry`() = runTest(mainRule.dispatcher) {
		jobs.failure = NetworkError(ErrorReason.NoConnection)
		val viewModel = JobDetailViewModel(jobs, "v1")
		advanceUntilIdle()
		assertTrue(viewModel.state.value is UiState.Error)

		jobs.failure = null
		jobs.jobs["v1"] = sampleJob("v1")
		viewModel.load()
		advanceUntilIdle()

		assertEquals(UiState.Success(sampleJob("v1")), viewModel.state.value)
	}

	@Test
	fun `saving the job marks it as saved and notifies`() = runTest(mainRule.dispatcher) {
		jobs.jobs["v1"] = sampleJob("v1")
		val viewModel = JobDetailViewModel(jobs, "v1")
		advanceUntilIdle()

		viewModel.toggleSaved()
		advanceUntilIdle()

		assertEquals(listOf("v1"), jobs.savedIds)
		assertEquals(UiState.Success(sampleJob("v1").copy(saved = true)), viewModel.state.value)
		assertEquals(UiText.Plain("Vaga salva."), viewModel.notice.value)
		assertFalse(viewModel.saving.value)
	}

	@Test
	fun `removing a saved job unmarks it`() = runTest(mainRule.dispatcher) {
		jobs.jobs["v1"] = sampleJob("v1").copy(saved = true)
		jobs.savedIds += "v1"
		val viewModel = JobDetailViewModel(jobs, "v1")
		advanceUntilIdle()

		viewModel.toggleSaved()
		advanceUntilIdle()

		assertTrue(jobs.savedIds.isEmpty())
		assertEquals(UiState.Success(sampleJob("v1")), viewModel.state.value)
		assertEquals(UiText.Plain("Vaga removida das salvas."), viewModel.notice.value)
	}

	@Test
	fun `save failure keeps the job and shows the error`() = runTest(mainRule.dispatcher) {
		jobs.jobs["v1"] = sampleJob("v1")
		jobs.saveFailure = NetworkError(ErrorReason.NoConnection)
		val viewModel = JobDetailViewModel(jobs, "v1")
		advanceUntilIdle()

		viewModel.toggleSaved()
		advanceUntilIdle()

		assertEquals(UiState.Success(sampleJob("v1")), viewModel.state.value)
		assertEquals(UiText.Resource(R.string.error_no_connection), viewModel.notice.value)
		assertFalse(viewModel.saving.value)
	}
}
