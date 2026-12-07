package br.com.curriculostar.app.ui.jobs

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.testutil.FakeJobRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleJob
import br.com.curriculostar.app.ui.common.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
}
