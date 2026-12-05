package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.testutil.FakeAnalysisRepository
import br.com.curriculostar.app.testutil.FakeExperienceRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleExperience
import br.com.curriculostar.app.ui.common.UiText
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExperienceEditorViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val repository = FakeExperienceRepository()

	private fun newViewModel() = ExperienceEditorViewModel(repository, FakeAnalysisRepository(), resumeId = "c1", experienceId = null)

	private fun ExperienceEditorViewModel.fillRequired() {
		chooseType(ExperienceType.INTERNSHIP)
		change(ExperienceField.ORGANIZATION, "Prefeitura de Hortolândia")
		chooseStartDate(LocalDate.of(2025, 3, 1))
	}

	@Test
	fun `new form cannot be saved and shows no errors before touching the fields`() {
		val viewModel = newViewModel()

		assertFalse(viewModel.state.value.canSave)
		assertEquals(emptyMap<ExperienceField, UiText>(), viewModel.state.value.visibleErrors)
	}

	@Test
	fun `end date before the start date cannot be saved`() {
		val viewModel = newViewModel()
		viewModel.fillRequired()

		viewModel.chooseEndDate(LocalDate.of(2025, 2, 1))

		assertEquals(
			UiText.Resource(R.string.experience_end_before_start),
			viewModel.state.value.visibleErrors[ExperienceField.END_DATE],
		)
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `marking as current clears the end date`() {
		val viewModel = newViewModel()
		viewModel.fillRequired()
		viewModel.chooseEndDate(LocalDate.of(2025, 2, 1))

		viewModel.markAsCurrent(true)

		assertNull(viewModel.state.value.form.endDate)
		assertTrue(viewModel.state.value.canSave)
	}

	@Test
	fun `STAR field longer than 1000 characters cannot be saved`() {
		val viewModel = newViewModel()
		viewModel.fillRequired()

		viewModel.change(ExperienceField.RESULT, "a".repeat(1001))

		assertEquals(UiText.Resource(R.string.field_too_long, listOf(1000)), viewModel.state.value.visibleErrors[ExperienceField.RESULT])
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `saving a new experience creates it in the resume`() = runTest(mainRule.dispatcher) {
		val viewModel = newViewModel()
		viewModel.fillRequired()
		viewModel.change(ExperienceField.ACTION, "Organizei o atendimento por senhas.")

		viewModel.save()
		advanceUntilIdle()

		assertTrue(viewModel.state.value.saved)
		val (resume, data) = repository.experiences.values.single()
		assertEquals("c1", resume)
		assertEquals(ExperienceType.INTERNSHIP, data.type)
		assertEquals("2025-03-01", data.startDate)
		assertNull(data.endDate)
		assertNull(data.situation)
		assertEquals("Organizei o atendimento por senhas.", data.action)
	}

	@Test
	fun `edit loads the experience and saves to the same id`() = runTest(mainRule.dispatcher) {
		repository.experiences["e9"] = "c1" to sampleExperience("IFSP")
		val viewModel = ExperienceEditorViewModel(repository, FakeAnalysisRepository(), resumeId = "c1", experienceId = "e9")
		advanceUntilIdle()

		assertEquals("IFSP", viewModel.state.value.form.value(ExperienceField.ORGANIZATION))
		assertTrue(viewModel.state.value.form.current)
		viewModel.change(ExperienceField.ORGANIZATION, "IFSP Hortolândia")
		viewModel.save()
		advanceUntilIdle()

		assertEquals(setOf("e9"), repository.experiences.keys)
		assertEquals("IFSP Hortolândia", repository.experiences.getValue("e9").second.organization)
	}

	@Test
	fun `server period error shows on the end date`() = runTest(mainRule.dispatcher) {
		val viewModel = newViewModel()
		viewModel.fillRequired()
		repository.failure = NetworkError(
			ErrorReason.Server("A requisição tem dados inválidos."),
			status = 400,
			fields = mapOf("periodValid" to "A data de fim não pode ser anterior à de início."),
		)

		viewModel.save()
		advanceUntilIdle()

		assertEquals(
			UiText.Plain("A data de fim não pode ser anterior à de início."),
			viewModel.state.value.visibleErrors[ExperienceField.END_DATE],
		)
	}
}
