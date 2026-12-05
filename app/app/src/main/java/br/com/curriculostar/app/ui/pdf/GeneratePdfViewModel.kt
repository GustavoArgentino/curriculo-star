package br.com.curriculostar.app.ui.pdf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.UNEXPECTED_ERROR
import br.com.curriculostar.app.data.experience.ExperienceRepository
import br.com.curriculostar.app.data.gap.Gap
import br.com.curriculostar.app.data.gap.findGaps
import br.com.curriculostar.app.data.pdf.PdfFile
import br.com.curriculostar.app.data.pdf.PdfRepository
import br.com.curriculostar.app.data.resume.ResumeRepository
import br.com.curriculostar.app.ui.common.runWithError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface GeneratePdfUiState {
	data object Idle : GeneratePdfUiState
	data object Generating : GeneratePdfUiState
	data class WithGaps(val resumeId: String, val gaps: List<Gap>) : GeneratePdfUiState
	class Ready(val file: PdfFile) : GeneratePdfUiState
	data class Error(val message: String) : GeneratePdfUiState
}

class GeneratePdfViewModel(
	private val resumes: ResumeRepository,
	private val experiences: ExperienceRepository,
	private val pdfs: PdfRepository,
) : ViewModel() {

	private val _state = MutableStateFlow<GeneratePdfUiState>(GeneratePdfUiState.Idle)
	val state: StateFlow<GeneratePdfUiState> = _state.asStateFlow()

	fun generate(resumeId: String) {
		if (_state.value == GeneratePdfUiState.Generating) return
		_state.value = GeneratePdfUiState.Generating
		viewModelScope.launch {
			runWithError(onFail = { error ->
				_state.value = if (error.gaps.isNotEmpty()) {
					GeneratePdfUiState.WithGaps(resumeId, error.gaps)
				} else {
					GeneratePdfUiState.Error(error.message ?: UNEXPECTED_ERROR)
				}
			}) {
				val gaps = findGaps(
					resumes.search(resumeId).data,
					experiences.list(resumeId),
				)
				_state.value = if (gaps.isNotEmpty()) {
					GeneratePdfUiState.WithGaps(resumeId, gaps)
				} else {
					GeneratePdfUiState.Ready(pdfs.download(resumeId))
				}
			}
		}
	}

	fun complete() {
		_state.value = GeneratePdfUiState.Idle
	}
}
