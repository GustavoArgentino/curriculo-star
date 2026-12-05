package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.status.StatusRepository
import br.com.curriculostar.app.data.status.dto.ServerStatus
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServerStatusViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private class FakeStatusRepository(var response: Result<ServerStatus>) : StatusRepository {
		override suspend fun getStatus(): ServerStatus = response.getOrThrow()
	}

	@Test
	fun `starts loading and shows connected when the server responds`() = runTest(mainRule.dispatcher) {
		val viewModel = ServerStatusViewModel(FakeStatusRepository(Result.success(ServerStatus("UP"))))

		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()
		assertEquals(UiState.Success(ServerStatus("UP")), viewModel.state.value)
	}

	@Test
	fun `shows the error message when the server cannot be reached`() = runTest(mainRule.dispatcher) {
		val error = NetworkError(ErrorReason.NoConnection)
		val viewModel = ServerStatusViewModel(FakeStatusRepository(Result.failure(error)))

		advanceUntilIdle()
		assertEquals(UiState.Error(UiText.Resource(R.string.error_no_connection)), viewModel.state.value)
	}

	@Test
	fun `retry loads again and shows connected when the server is back`() = runTest(mainRule.dispatcher) {
		val repository = FakeStatusRepository(Result.failure(NetworkError(ErrorReason.NoConnection)))
		val viewModel = ServerStatusViewModel(repository)
		advanceUntilIdle()

		repository.response = Result.success(ServerStatus("UP"))
		viewModel.load()
		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()
		assertEquals(UiState.Success(ServerStatus("UP")), viewModel.state.value)
	}

	@Test
	fun `retry discards the response of an earlier load`() = runTest(mainRule.dispatcher) {
		val earlier = CompletableDeferred<ServerStatus>()
		val repository = object : StatusRepository {
			var calls = 0
			override suspend fun getStatus(): ServerStatus = if (calls++ == 0) earlier.await() else ServerStatus("UP")
		}
		val viewModel = ServerStatusViewModel(repository)
		advanceUntilIdle()

		viewModel.load()
		advanceUntilIdle()
		earlier.complete(ServerStatus("DOWN"))
		advanceUntilIdle()

		assertEquals(UiState.Success(ServerStatus("UP")), viewModel.state.value)
	}
}
