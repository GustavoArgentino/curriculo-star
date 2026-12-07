package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.testutil.FakeExperienceRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleExperience
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExperiencesViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val repository = FakeExperienceRepository()

	@Test
	fun `loads the resume experiences`() = runTest(mainRule.dispatcher) {
		repository.experiences["e1"] = "c1" to sampleExperience("IFSP")
		repository.experiences["e2"] = "another" to sampleExperience("Outra empresa")
		val viewModel = ExperiencesViewModel(repository, "c1")

		viewModel.load()
		assertEquals(UiState.Loading, viewModel.state.value)
		advanceUntilIdle()

		assertEquals(UiState.Success(listOf(Experience("e1", sampleExperience("IFSP")))), viewModel.state.value)
	}

	@Test
	fun `shows empty when the resume has no experiences`() = runTest(mainRule.dispatcher) {
		val viewModel = ExperiencesViewModel(repository, "c1")

		viewModel.load()
		advanceUntilIdle()

		assertEquals(UiState.Empty, viewModel.state.value)
	}

	@Test
	fun `shows the error when the list does not load`() = runTest(mainRule.dispatcher) {
		repository.failure = NetworkError(ErrorReason.NoConnection)
		val viewModel = ExperiencesViewModel(repository, "c1")

		viewModel.load()
		advanceUntilIdle()

		assertEquals(UiState.Error(UiText.Resource(R.string.error_no_connection)), viewModel.state.value)
	}

	@Test
	fun `delete removes the experience and refreshes the list`() = runTest(mainRule.dispatcher) {
		repository.experiences["e1"] = "c1" to sampleExperience("IFSP")
		val viewModel = ExperiencesViewModel(repository, "c1")
		viewModel.load()
		advanceUntilIdle()

		viewModel.delete("e1")
		advanceUntilIdle()

		assertEquals(UiState.Empty, viewModel.state.value)
	}
}
