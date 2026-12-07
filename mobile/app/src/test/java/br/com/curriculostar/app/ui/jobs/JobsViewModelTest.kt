package br.com.curriculostar.app.ui.jobs

import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.ErrorReason
import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.job.dto.JobSearch
import br.com.curriculostar.app.testutil.FakeAnalysisRepository
import br.com.curriculostar.app.testutil.FakeJobRepository
import br.com.curriculostar.app.testutil.FakePreferences
import br.com.curriculostar.app.testutil.FakeResumeRepository
import br.com.curriculostar.app.testutil.MainDispatcherRule
import br.com.curriculostar.app.testutil.sampleData
import br.com.curriculostar.app.testutil.sampleJob
import br.com.curriculostar.app.ui.common.UiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JobsViewModelTest {

	@get:Rule
	val mainRule = MainDispatcherRule()

	private val resumes = FakeResumeRepository()
	private val jobs = FakeJobRepository()
	private val preferences = FakePreferences()
	private val analyses = FakeAnalysisRepository()

	private fun create() = JobsViewModel(resumes, jobs, preferences, analyses)

	@Test
	fun `uses the last chosen resume to fill without searching on its own`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		resumes.resumes["c2"] = sampleData("Estágio em TI").copy(city = "Campinas")
		preferences.selected = "c2"

		val viewModel = create()
		advanceUntilIdle()

		val state = viewModel.state.value
		assertEquals("c2", state.selectedResume)
		assertEquals("TI", state.keyword)
		assertEquals("Campinas", state.city)
		assertEquals(emptyList<Pair<String, String>>(), jobs.searches)
		assertEquals(SearchUiState.Idle, state.search)
	}

	@Test
	fun `drops the internship prefix from the title to fill the keyword`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Estágio em Desenvolvimento Android")

		val viewModel = create()
		advanceUntilIdle()

		assertEquals("Desenvolvimento Android", viewModel.state.value.keyword)
	}

	@Test
	fun `without a previous choice uses the first resume and remembers it`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")

		val viewModel = create()
		advanceUntilIdle()

		assertEquals("c1", viewModel.state.value.selectedResume)
		assertEquals("Auxiliar administrativo", viewModel.state.value.keyword)
		assertEquals("c1", preferences.selected)
	}

	@Test
	fun `switching resume remembers the choice and fills the fields`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		resumes.resumes["c2"] = sampleData("Estágio em TI").copy(city = null)
		val viewModel = create()
		advanceUntilIdle()

		viewModel.selectResume("c2")
		advanceUntilIdle()

		assertEquals("c2", preferences.selected)
		assertEquals("TI", viewModel.state.value.keyword)
		assertEquals("", viewModel.state.value.city)
		assertEquals(emptyList<Pair<String, String>>(), jobs.searches)
	}

	@Test
	fun `without resumes the search starts empty and works`() = runTest(mainRule.dispatcher) {
		val viewModel = create()
		advanceUntilIdle()

		assertNull(viewModel.state.value.selectedResume)
		assertEquals(SearchUiState.Idle, viewModel.state.value.search)

		viewModel.changeKeyword("Kotlin")
		viewModel.search()
		assertEquals(SearchUiState.Searching, viewModel.state.value.search)
		advanceUntilIdle()

		assertEquals(listOf("Kotlin" to ""), jobs.searches)
		assertEquals(SearchUiState.Result(listOf(sampleJob("v1")), outdated = false), viewModel.state.value.search)
	}

	@Test
	fun `search without results shows the empty state`() = runTest(mainRule.dispatcher) {
		jobs.response = JobSearch(jobs = emptyList(), outdated = false)
		val viewModel = create()
		advanceUntilIdle()

		viewModel.search()
		advanceUntilIdle()

		assertEquals(SearchUiState.Empty, viewModel.state.value.search)
	}

	@Test
	fun `stored jobs arrive marked as outdated`() = runTest(mainRule.dispatcher) {
		jobs.response = JobSearch(jobs = listOf(sampleJob("v9")), outdated = true)
		val viewModel = create()
		advanceUntilIdle()

		viewModel.search()
		advanceUntilIdle()

		assertEquals(SearchUiState.Result(listOf(sampleJob("v9")), outdated = true), viewModel.state.value.search)
	}

	@Test
	fun `search failure shows the error`() = runTest(mainRule.dispatcher) {
		jobs.failure = NetworkError(ErrorReason.Server("A busca de vagas não está respondendo."))
		val viewModel = create()
		advanceUntilIdle()

		viewModel.search()
		advanceUntilIdle()

		assertEquals(SearchUiState.Error(UiText.Plain("A busca de vagas não está respondendo.")), viewModel.state.value.search)
	}

	@Test
	fun `what was typed before the resume loads is not overwritten`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		val viewModel = create()

		viewModel.changeKeyword("Kotlin")
		advanceUntilIdle()

		assertEquals("c1", viewModel.state.value.selectedResume)
		assertEquals("Kotlin", viewModel.state.value.keyword)
	}

	@Test
	fun `failure loading resumes does not block the search`() = runTest(mainRule.dispatcher) {
		resumes.failure = ErrorReason.NoConnection
		val viewModel = create()
		advanceUntilIdle()

		viewModel.changeCity("Campinas")
		viewModel.search()
		advanceUntilIdle()

		assertEquals(listOf("" to "Campinas"), jobs.searches)
	}

	@Test
	fun `saved filter without jobs shows the empty state`() = runTest(mainRule.dispatcher) {
		val viewModel = create()
		advanceUntilIdle()

		viewModel.show(JobFilter.Saved)
		assertEquals(SearchUiState.Searching, viewModel.state.value.saved)
		advanceUntilIdle()

		assertEquals(JobFilter.Saved, viewModel.state.value.filter)
		assertEquals(SearchUiState.Empty, viewModel.state.value.saved)
	}

	@Test
	fun `saved filter lists the saved jobs`() = runTest(mainRule.dispatcher) {
		jobs.savedIds += "v3"
		val viewModel = create()
		advanceUntilIdle()

		viewModel.show(JobFilter.Saved)
		advanceUntilIdle()

		assertEquals(
			SearchUiState.Result(listOf(sampleJob("v3").copy(saved = true)), outdated = false),
			viewModel.state.value.saved,
		)
	}

	@Test
	fun `failure loading saved jobs shows the error`() = runTest(mainRule.dispatcher) {
		val viewModel = create()
		advanceUntilIdle()
		jobs.failure = NetworkError(ErrorReason.NoConnection)

		viewModel.show(JobFilter.Saved)
		advanceUntilIdle()

		assertEquals(SearchUiState.Error(UiText.Resource(R.string.error_no_connection)), viewModel.state.value.saved)
	}

	@Test
	fun `saving in the detail marks the job in the search list`() = runTest(mainRule.dispatcher) {
		val viewModel = create()
		advanceUntilIdle()
		viewModel.search()
		advanceUntilIdle()

		jobs.save("v1")
		advanceUntilIdle()

		assertEquals(
			SearchUiState.Result(listOf(sampleJob("v1").copy(saved = true)), outdated = false),
			viewModel.state.value.search,
		)
	}

	@Test
	fun `removing in the detail refreshes the open saved filter`() = runTest(mainRule.dispatcher) {
		jobs.savedIds += "v3"
		val viewModel = create()
		advanceUntilIdle()
		viewModel.show(JobFilter.Saved)
		advanceUntilIdle()

		jobs.removeSaved("v3")
		advanceUntilIdle()

		assertEquals(SearchUiState.Empty, viewModel.state.value.saved)
	}

	@Test
	fun `the list shows the scores already calculated for the selected resume`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		analyses.scores["c1"] = mutableMapOf("v1" to 72)
		val viewModel = create()
		advanceUntilIdle()

		viewModel.search()
		advanceUntilIdle()

		assertEquals(mapOf("v1" to 72), viewModel.state.value.scores)
		assertEquals("c1" to listOf("v1"), analyses.scoreQueries.last())
	}

	@Test
	fun `switching resume switches the shown scores`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		resumes.resumes["c2"] = sampleData("Estágio em TI")
		analyses.scores["c1"] = mutableMapOf("v1" to 72)
		analyses.scores["c2"] = mutableMapOf("v1" to 35)
		val viewModel = create()
		advanceUntilIdle()
		viewModel.search()
		advanceUntilIdle()

		viewModel.selectResume("c2")
		advanceUntilIdle()

		assertEquals(mapOf("v1" to 35), viewModel.state.value.scores)
	}

	@Test
	fun `returning to the screen fetches the scores calculated in the detail`() = runTest(mainRule.dispatcher) {
		resumes.resumes["c1"] = sampleData("Auxiliar administrativo")
		val viewModel = create()
		advanceUntilIdle()
		viewModel.search()
		advanceUntilIdle()
		assertEquals(emptyMap<String, Int>(), viewModel.state.value.scores)

		analyses.scores["c1"] = mutableMapOf("v1" to 80)
		viewModel.updateScores()
		advanceUntilIdle()

		assertEquals(mapOf("v1" to 80), viewModel.state.value.scores)
	}
}
