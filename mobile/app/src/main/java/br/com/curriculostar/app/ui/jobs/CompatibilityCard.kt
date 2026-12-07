package br.com.curriculostar.app.ui.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.data.analysis.dto.CompatibilityResult
import br.com.curriculostar.app.ui.common.asString

@Composable
fun CompatibilityCard(
	state: CompatibilityUiState,
	onCalculate: () -> Unit,
	onRetry: () -> Unit,
) {
	Card(
		modifier = Modifier.fillMaxWidth(),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
	) {
		Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				Icon(Icons.Outlined.Rule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
				Text("Compatibilidade", style = MaterialTheme.typography.titleMedium)
			}
			when (state) {
				CompatibilityUiState.Opening -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
				CompatibilityUiState.NoResume -> {
					Text(
						"Crie um currículo na aba Currículos para calcular o quanto ele combina com esta vaga.",
						style = MaterialTheme.typography.bodyMedium,
					)
					FilledTonalButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
						Text("Calcular compatibilidade")
					}
				}
				is CompatibilityUiState.NoCalculation -> {
					Text(
						"Compare o currículo \"${state.resume.title}\" com esta vaga.",
						style = MaterialTheme.typography.bodyMedium,
					)
					FilledTonalButton(onClick = onCalculate, modifier = Modifier.fillMaxWidth()) {
						Text("Calcular compatibilidade")
					}
				}
				is CompatibilityUiState.Calculating -> {
					Text(
						"Comparando \"${state.resume.title}\" com a vaga. Isso pode levar alguns segundos…",
						style = MaterialTheme.typography.bodyMedium,
					)
					LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
				}
				is CompatibilityUiState.Ready -> {
					Result(state.resume.title, state.result)
					OutlinedButton(onClick = onCalculate, modifier = Modifier.fillMaxWidth()) {
						Text("Calcular de novo")
					}
				}
				is CompatibilityUiState.Failed -> {
					Text(state.message.asString(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
					OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
						Text("Tentar de novo")
					}
				}
			}
		}
	}
}

@Composable
private fun Result(title: String, result: CompatibilityResult) {
	Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
		Text(
			"${result.score}",
			style = MaterialTheme.typography.displaySmall,
			fontWeight = FontWeight.Bold,
			color = scoreColor(result.score),
		)
		Text("de 100", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 6.dp))
	}
	Text(
		"Currículo \"$title\"",
		style = MaterialTheme.typography.bodySmall,
		color = MaterialTheme.colorScheme.onSurfaceVariant,
	)
	Listing("Pontos fortes", result.strengths, Icons.Outlined.CheckCircle, MaterialTheme.colorScheme.primary)
	Listing("Lacunas", result.gaps, Icons.Outlined.ReportProblem, MaterialTheme.colorScheme.error)
	Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
		Icon(
			Icons.Outlined.Info,
			contentDescription = null,
			tint = MaterialTheme.colorScheme.onSurfaceVariant,
			modifier = Modifier.size(16.dp),
		)
		Text(
			"Baseado na descrição da vaga.",
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}

@Composable
private fun Listing(title: String, items: List<String>, icon: ImageVector, color: Color) {
	if (items.isEmpty()) return
	Text(title, style = MaterialTheme.typography.titleSmall)
	items.forEach { item ->
		Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp).padding(top = 2.dp))
			Text(item, style = MaterialTheme.typography.bodyMedium)
		}
	}
}

@Composable
fun scoreColor(score: Int): Color = when {
	score >= 60 -> MaterialTheme.colorScheme.primary
	score >= 30 -> MaterialTheme.colorScheme.tertiary
	else -> MaterialTheme.colorScheme.error
}
