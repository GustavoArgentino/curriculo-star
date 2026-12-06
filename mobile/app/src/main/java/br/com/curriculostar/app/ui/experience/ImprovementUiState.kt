package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.ui.common.UiText

sealed interface ImprovementUiState {
	val experienceKey: Int?

	data object Idle : ImprovementUiState {
		override val experienceKey: Int? = null
	}

	data class Processing(override val experienceKey: Int) : ImprovementUiState
	data class Failed(override val experienceKey: Int, val message: UiText) : ImprovementUiState
	data class Suggested(override val experienceKey: Int, val original: String, val suggestion: String) : ImprovementUiState
}
