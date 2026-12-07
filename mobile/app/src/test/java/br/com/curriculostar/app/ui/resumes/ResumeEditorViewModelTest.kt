package br.com.curriculostar.app.ui.resumes

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.testutil.FakeResumeRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleData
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
class ResumeEditorViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val repository = FakeResumeRepository()

	private fun ResumeEditorViewModel.fillRequired() {
		change(ResumeField.TITLE, "Estágio em TI")
		change(ResumeField.FULL_NAME, "Ana Souza")
		change(ResumeField.EMAIL, "ana@exemplo.com")
	}

	@Test
	fun `new form shows no errors before touching the fields and cannot be saved`() {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)

		val state = viewModel.state.value
		assertEquals(emptyMap<ResumeField, UiText>(), state.visibleErrors)
		assertFalse(state.canSave)
	}

	@Test
	fun `shows the error below the field when the email is invalid`() {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)
		viewModel.fillRequired()

		viewModel.change(ResumeField.EMAIL, "ana@")

		assertEquals(UiText.Resource(R.string.email_invalid), viewModel.state.value.visibleErrors[ResumeField.EMAIL])
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `title longer than 80 characters cannot be saved`() {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)
		viewModel.fillRequired()

		viewModel.change(ResumeField.TITLE, "a".repeat(81))

		assertEquals(UiText.Resource(R.string.field_too_long, listOf(80)), viewModel.state.value.visibleErrors[ResumeField.TITLE])
		assertFalse(viewModel.state.value.canSave)
	}

	@Test
	fun `adds and removes skills within the limits`() {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)

		viewModel.addSkill("  Kotlin ")
		viewModel.addSkill("kotlin")
		assertEquals(UiText.Resource(R.string.skill_duplicate), viewModel.state.value.skillError)
		viewModel.addSkill("Excel")
		viewModel.removeSkill("Kotlin")
		viewModel.addSkill("a".repeat(41))

		assertEquals(listOf("Excel"), viewModel.state.value.form.skills)
		assertEquals(UiText.Resource(R.string.skill_too_long, listOf(40)), viewModel.state.value.skillError)
	}

	@Test
	fun `does not accept more than 30 skills`() {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)

		repeat(31) { viewModel.addSkill("Habilidade $it") }

		assertEquals(30, viewModel.state.value.form.skills.size)
		assertEquals(UiText.Resource(R.string.skills_too_many, listOf(30)), viewModel.state.value.skillError)
	}

	@Test
	fun `saving a new resume creates it on the server`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)
		viewModel.fillRequired()
		viewModel.addSkill("Kotlin")

		assertTrue(viewModel.state.value.canSave)
		viewModel.save()
		assertTrue(viewModel.state.value.saving)
		advanceUntilIdle()

		assertTrue(viewModel.state.value.saved)
		val saved = repository.resumes.values.single()
		assertEquals("Estágio em TI", saved.title)
		assertEquals(null, saved.city)
		assertEquals(listOf("Kotlin"), saved.skills)
	}

	@Test
	fun `edit loads the resume and save updates the same id`() = runTest(mainRule.dispatcher) {
		repository.resumes["c7"] = sampleData("Estágio em TI")
		val viewModel = ResumeEditorViewModel(repository, resumeId = "c7")
		assertTrue(viewModel.state.value.loading)
		advanceUntilIdle()

		assertEquals("Estágio em TI", viewModel.state.value.form.title)
		viewModel.change(ResumeField.TITLE, "Desenvolvedor Júnior")
		viewModel.save()
		advanceUntilIdle()

		assertEquals(setOf("c7"), repository.resumes.keys)
		assertEquals("Desenvolvedor Júnior", repository.resumes.getValue("c7").title)
	}

	@Test
	fun `shows the message when the server rejects the save`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)
		viewModel.fillRequired()
		repository.failure = ErrorReason.Server("A requisição tem dados inválidos.")

		viewModel.save()
		advanceUntilIdle()

		assertFalse(viewModel.state.value.saved)
		assertFalse(viewModel.state.value.saving)
		assertEquals(UiText.Plain("A requisição tem dados inválidos."), viewModel.state.value.saveError)
	}

	@Test
	fun `shows the server reported error below the field`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, resumeId = null)
		viewModel.fillRequired()
		repository.errorWithFields = NetworkError(
			ErrorReason.Server("A requisição tem dados inválidos."),
			status = 400,
			fields = mapOf("email" to "Informe um e-mail válido."),
		)

		viewModel.save()
		advanceUntilIdle()

		assertEquals(UiText.Plain("Informe um e-mail válido."), viewModel.state.value.visibleErrors[ResumeField.EMAIL])
		assertFalse(viewModel.state.value.saved)
	}

	@Test
	fun `nonexistent resume or one from another user shows not found`() = runTest(mainRule.dispatcher) {
		val viewModel = ResumeEditorViewModel(repository, resumeId = "from-another-user")
		advanceUntilIdle()

		assertTrue(viewModel.state.value.notFound)
		assertFalse(viewModel.state.value.canSave)
	}
}
