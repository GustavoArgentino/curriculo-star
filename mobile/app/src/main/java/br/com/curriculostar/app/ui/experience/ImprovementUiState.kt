package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.ui.common.UiText

sealed interface ImprovementUiState {
	fun belongsTo(key: Int): Boolean = when (this) {
		Idle -> false
		is Processing -> experienceKey == key
		is Failed -> experienceKey == key
		is Suggested -> experienceKey == key
	}

	data object Idle : ImprovementUiState
	data class Processing(val experienceKey: Int) : ImprovementUiState
	data class Failed(val experienceKey: Int, val message: UiText) : ImprovementUiState
	data class Suggested(val experienceKey: Int, val original: String, val suggestion: String) : ImprovementUiState
}
