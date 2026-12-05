package br.com.curriculostar.app.ui.login

import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.auth.AuthRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private class FakeAuthRepository(var failure: Exception? = null) : AuthRepository {
		val tokensReceived = mutableListOf<String>()

		override suspend fun signInWithGoogle(idToken: String) {
			tokensReceived += idToken
			failure?.let { throw it }
		}
	}

	@Test
	fun `starts idle`() {
		val viewModel = LoginViewModel(FakeAuthRepository())

		assertEquals(LoginUiState.Idle, viewModel.state.value)
	}

	@Test
	fun `sends the Google token to the server and shows signing in while waiting`() = runTest(mainRule.dispatcher) {
		val repository = FakeAuthRepository()
		val viewModel = LoginViewModel(repository)

		viewModel.signInWithToken("token-do-google")
		assertEquals(LoginUiState.SigningIn, viewModel.state.value)
		advanceUntilIdle()

		assertEquals(listOf("token-do-google"), repository.tokensReceived)
		assertEquals(LoginUiState.Idle, viewModel.state.value)
	}

	@Test
	fun `shows the server message when login fails`() = runTest(mainRule.dispatcher) {
		val viewModel = LoginViewModel(FakeAuthRepository(NetworkError(ErrorReason.Server("Não foi possível entrar com o Google. Tente de novo."))))

		viewModel.signInWithToken("token-rejected")
		advanceUntilIdle()

		assertEquals(LoginUiState.Error(UiText.Plain("Não foi possível entrar com o Google. Tente de novo.")), viewModel.state.value)
	}

	@Test
	fun `explains when the user cancels the account choice`() {
		val viewModel = LoginViewModel(FakeAuthRepository())

		viewModel.googleCancelled()

		assertEquals(LoginUiState.Error(UiText.Plain("Você cancelou o login com o Google.")), viewModel.state.value)
	}

	@Test
	fun `shows the Google failure without calling the server`() {
		val repository = FakeAuthRepository()
		val viewModel = LoginViewModel(repository)

		viewModel.googleFailed("Nenhuma conta Google foi encontrada neste aparelho.")

		assertEquals(LoginUiState.Error(UiText.Plain("Nenhuma conta Google foi encontrada neste aparelho.")), viewModel.state.value)
		assertEquals(emptyList<String>(), repository.tokensReceived)
	}
}
