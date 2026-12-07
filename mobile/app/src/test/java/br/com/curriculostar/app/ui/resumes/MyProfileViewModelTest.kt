package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.profile.ProfileRepository
import br.com.curriculostar.app.data.profile.dto.Profile
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MyProfileViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private class FakeProfileRepository(var response: Result<Profile>) : ProfileRepository {
		override suspend fun myProfile(): Profile = response.getOrThrow()
	}

	private val ana = Profile(name = "Ana Souza", email = "ana@exemplo.com")

	@Test
	fun `loads the signed in user profile`() = runTest(mainRule.dispatcher) {
		val viewModel = MyProfileViewModel(FakeProfileRepository(Result.success(ana)))

		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()
		assertEquals(UiState.Success(ana), viewModel.state.value)
	}

	@Test
	fun `shows the error and allows retry`() = runTest(mainRule.dispatcher) {
		val repository = FakeProfileRepository(Result.failure(NetworkError(ErrorReason.NoConnection)))
		val viewModel = MyProfileViewModel(repository)
		advanceUntilIdle()
		assertEquals(UiState.Error(UiText.Resource(R.string.error_no_connection)), viewModel.state.value)

		repository.response = Result.success(ana)
		viewModel.load()
		advanceUntilIdle()
		assertEquals(UiState.Success(ana), viewModel.state.value)
	}
}
