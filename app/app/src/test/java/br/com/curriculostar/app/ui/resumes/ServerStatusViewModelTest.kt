package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.status.ServerStatus
import br.com.curriculostar.app.data.status.StatusRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.ui.common.UiState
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
		override suspend fun query(): ServerStatus = response.getOrThrow()
	}

	@Test
	fun `starts loading and shows connected when the server responds`() = runTest(mainRule.dispatcher) {
		val viewModel = ServerStatusViewModel(FakeStatusRepository(Result.success(ServerStatus("ok", "ok"))))

		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()
		assertEquals(UiState.Success(ServerStatus("ok", "ok")), viewModel.state.value)
	}

	@Test
	fun `shows the error message when the server cannot be reached`() = runTest(mainRule.dispatcher) {
		val error = NetworkError("Não foi possível conectar ao servidor.")
		val viewModel = ServerStatusViewModel(FakeStatusRepository(Result.failure(error)))

		advanceUntilIdle()
		assertEquals(UiState.Error("Não foi possível conectar ao servidor."), viewModel.state.value)
	}

	@Test
	fun `retry loads again and shows connected when the server is back`() = runTest(mainRule.dispatcher) {
		val repository = FakeStatusRepository(Result.failure(NetworkError("Não foi possível conectar ao servidor.")))
		val viewModel = ServerStatusViewModel(repository)
		advanceUntilIdle()

		repository.response = Result.success(ServerStatus("ok", "ok"))
		viewModel.load()
		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()
		assertEquals(UiState.Success(ServerStatus("ok", "ok")), viewModel.state.value)
	}
}
