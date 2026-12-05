package br.com.curriculostar.app.ui.experience

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.ui.common.asString

private data class StarPart(val field: ExperienceField, val title: String)

private val PARTS = listOf(
	StarPart(ExperienceField.SITUATION, "Situação"),
	StarPart(ExperienceField.TASK, "Tarefa"),
	StarPart(ExperienceField.ACTION, "Ação"),
	StarPart(ExperienceField.RESULT, "Resultado"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImprovementPanel(
	state: ExperienceEditorUiState,
	onImprove: () -> Unit,
	onAccept: (ExperienceField) -> Unit,
	onAcceptAll: () -> Unit,
	onDiscard: () -> Unit,
	onComplete: () -> Unit,
) {
	when (val improvement = state.improvement) {
		ImprovementUiState.Ready -> ImprovementButton(state, onImprove)
		ImprovementUiState.Processing -> Card(modifier = Modifier.fillMaxWidth()) {
			Row(
				modifier = Modifier.padding(16.dp),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(16.dp),
			) {
				CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
				Text(
					"A IA está reescrevendo sua experiência no formato STAR. Na primeira vez pode levar alguns minutos, enquanto o modelo é carregado.",
					style = MaterialTheme.typography.bodyMedium,
				)
			}
		}
		is ImprovementUiState.Failed -> Card(
			modifier = Modifier.fillMaxWidth(),
			colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
		) {
			Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
					Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
					Text(improvement.message.asString(), style = MaterialTheme.typography.bodyMedium)
				}
				FilledTonalButton(onClick = onImprove, enabled = state.canImproveWithAi) { Text("Tentar de novo") }
			}
		}
		is ImprovementUiState.Suggested -> Card(
			modifier = Modifier.fillMaxWidth(),
			colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
		) {
			Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
					Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
					Text("Sugestão da IA", style = MaterialTheme.typography.titleMedium)
				}
				Text(
					"Compare com o seu texto e escolha o que usar. Trechos entre [colchetes] são dados que só você sabe: complete antes de salvar.",
					style = MaterialTheme.typography.bodySmall,
				)
				PARTS.forEach { part ->
					HorizontalDivider()
					FieldComparison(
						title = part.title,
						original = (state.savedForm ?: state.form).value(part.field),
						suggestion = improvement.suggestion.value(part.field),
						accepted = part.field in improvement.accepted,
						onAccept = { onAccept(part.field) },
					)
				}
				HorizontalDivider()
				FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					FilledTonalButton(onClick = onAcceptAll) { Text("Aceitar tudo") }
					OutlinedButton(onClick = onDiscard) { Text("Descartar") }
					if (improvement.accepted.isNotEmpty()) {
						TextButton(onClick = onComplete) { Text("Concluir") }
					}
				}
				if (improvement.accepted.isNotEmpty()) {
					Text(
						"As sugestões aceitas já estão nos campos acima. Toque em \"Salvar experiência\" para guardar.",
						style = MaterialTheme.typography.bodySmall,
					)
				}
			}
		}
	}
}

@Composable
private fun ImprovementButton(state: ExperienceEditorUiState, onImprove: () -> Unit) {
	Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
		FilledTonalButton(onClick = onImprove, enabled = state.canImproveWithAi, modifier = Modifier.fillMaxWidth()) {
			Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
			Text("Melhorar com IA", modifier = Modifier.padding(start = 8.dp))
		}
		val reason = when {
			state.savedForm == null -> "Salve a experiência para pedir uma melhoria com IA."
			state.hasUnsavedChanges -> "Salve as alterações antes de pedir uma melhoria com IA."
			else -> null
		}
		reason?.let {
			Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
	}
}

@Composable
private fun FieldComparison(title: String, original: String, suggestion: String, accepted: Boolean, onAccept: () -> Unit) {
	Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
		Text(title, style = MaterialTheme.typography.titleSmall)
		Text("Seu texto", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		Text(original.ifBlank { "(vazio)" }, style = MaterialTheme.typography.bodyMedium)
		Text("Sugestão", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		Text(suggestion, style = MaterialTheme.typography.bodyMedium)
		if (accepted) {
			Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
				Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
				Text("Aplicada", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
			}
		} else {
			TextButton(onClick = onAccept) { Text("Usar sugestão") }
		}
	}
}
