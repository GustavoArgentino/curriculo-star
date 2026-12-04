package br.com.curriculostar.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import br.com.curriculostar.app.data.job.JobPosting
import br.com.curriculostar.app.data.job.JobRepository
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.asUiState
import br.com.curriculostar.app.ui.common.runWithError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JobDetailViewModel(private val jobs: JobRepository, private val jobId: String) : ViewModel() {

	private val _state = MutableStateFlow<UiState<JobPosting>>(UiState.Loading)
	val state: StateFlow<UiState<JobPosting>> = _state.asStateFlow()

	private val _saving = MutableStateFlow(false)
	val saving: StateFlow<Boolean> = _saving.asStateFlow()

	private val _notice = MutableStateFlow<String?>(null)
	val notice: StateFlow<String?> = _notice.asStateFlow()

	init {
		load()
	}

	fun load() {
		_state.value = UiState.Loading
		viewModelScope.launch { _state.value = asUiState { jobs.detail(jobId) } }
	}

	fun toggleSaved() {
		val job = (_state.value as? UiState.Success)?.data ?: return
		if (_saving.value) return
		_saving.value = true
		viewModelScope.launch {
			try {
				runWithError(onFail = { _notice.value = it.message ?: UNEXPECTED_ERROR }) {
					if (job.saved) jobs.removeSaved(job.id) else jobs.save(job.id)
					_state.value = UiState.Success(job.copy(saved = !job.saved))
					_notice.value = if (job.saved) "Vaga removida das salvas." else "Vaga salva."
				}
			} finally {
				_saving.value = false
			}
		}
	}

	fun noticeShown() {
		_notice.value = null
	}
}
