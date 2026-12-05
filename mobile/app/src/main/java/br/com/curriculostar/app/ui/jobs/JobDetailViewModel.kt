package br.com.curriculostar.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.job.JobRepository
import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.asUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JobDetailViewModel(private val jobs: JobRepository, private val jobId: String) : ViewModel() {

	private val _state = MutableStateFlow<UiState<JobPosting>>(UiState.Loading)
	val state: StateFlow<UiState<JobPosting>> = _state.asStateFlow()

	private var loadJob: Job? = null

	init {
		load()
	}

	fun load() {
		loadJob?.cancel()
		_state.value = UiState.Loading
		loadJob = viewModelScope.launch { _state.value = asUiState { jobs.detail(jobId) } }
	}
}
