package br.com.curriculostar.app.ui.login

import android.content.Context
import android.content.ContextWrapper
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.auth.AuthRepository
import br.com.curriculostar.app.data.auth.GoogleSignIn
import br.com.curriculostar.app.data.auth.dto.GoogleSignInResult
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.CompletableDeferred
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

	private val context: Context = ContextWrapper(null)

	private class FakeAuthRepository(var failure: Exception? = null) : AuthRepository {
		val tokensReceived = mutableListOf<String>()
		var answer: CompletableDeferred<Unit>? = null

		override suspend fun signInWithGoogle(idToken: String) {
			tokensReceived += idToken
			answer?.await()
			failure?.let { throw it }
		}
	}

	private class FakeGoogleSignIn(private val result: GoogleSignInResult) : GoogleSignIn {
		override suspend fun idToken(context: Context): GoogleSignInResult = result
	}

	@Test
	fun `starts idle`() {
		val viewModel = LoginViewModel(FakeAuthRepository(), FakeGoogleSignIn(GoogleSignInResult.Cancelled))

		assertEquals(LoginUiState.Idle, viewModel.state.value)
	}

	@Test
	fun `sends the Google token to the server and shows signing in while waiting`() = runTest(mainRule.dispatcher) {
		val repository = FakeAuthRepository().apply { answer = CompletableDeferred() }
		val viewModel = LoginViewModel(repository, FakeGoogleSignIn(GoogleSignInResult.Token("token-do-google")))

		viewModel.signIn(context)
		advanceUntilIdle()
		assertEquals(LoginUiState.SigningIn, viewModel.state.value)
		repository.answer?.complete(Unit)
		advanceUntilIdle()

		assertEquals(listOf("token-do-google"), repository.tokensReceived)
		assertEquals(LoginUiState.Idle, viewModel.state.value)
	}

	@Test
	fun `shows the server message when login fails`() = runTest(mainRule.dispatcher) {
		val failure = NetworkError(ErrorReason.Server("Não foi possível entrar com o Google. Tente de novo."))
		val viewModel = LoginViewModel(FakeAuthRepository(failure), FakeGoogleSignIn(GoogleSignInResult.Token("token-rejected")))

		viewModel.signIn(context)
		advanceUntilIdle()

		assertEquals(LoginUiState.Error(UiText.Plain("Não foi possível entrar com o Google. Tente de novo.")), viewModel.state.value)
	}

	@Test
	fun `explains when the user cancels the account choice`() = runTest(mainRule.dispatcher) {
		val viewModel = LoginViewModel(FakeAuthRepository(), FakeGoogleSignIn(GoogleSignInResult.Cancelled))

		viewModel.signIn(context)
		advanceUntilIdle()

		assertEquals(LoginUiState.Error(UiText.Resource(R.string.login_google_cancelled)), viewModel.state.value)
	}

	@Test
	fun `shows the Google failure without calling the server`() = runTest(mainRule.dispatcher) {
		val repository = FakeAuthRepository()
		val viewModel = LoginViewModel(repository, FakeGoogleSignIn(GoogleSignInResult.NoAccount))

		viewModel.signIn(context)
		advanceUntilIdle()

		assertEquals(LoginUiState.Error(UiText.Resource(R.string.login_google_no_account)), viewModel.state.value)
		assertEquals(emptyList<String>(), repository.tokensReceived)
	}
}
