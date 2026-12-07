package br.com.curriculostar.app.ui.experience

import br.com.curriculostar.app.data.analysis.dto.StarSuggestion
import br.com.curriculostar.app.ui.common.UiText

sealed interface ImprovementUiState {
	data object Ready : ImprovementUiState
	data object Processing : ImprovementUiState
	data class Failed(val message: UiText) : ImprovementUiState
	data class Suggested(val suggestion: StarSuggestion, val accepted: Set<ExperienceField> = emptySet()) : ImprovementUiState
}
