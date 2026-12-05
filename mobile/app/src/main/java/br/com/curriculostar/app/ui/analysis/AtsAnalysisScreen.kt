package br.com.curriculostar.app.ui.analysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.data.analysis.dto.AtsResult
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString

private const val MAX_PER_CRITERION = 25

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtsAnalysisScreen(resumeId: String, onBack: () -> Unit) {
	val viewModel = appViewModel { AtsAnalysisViewModel(it.analysisRepository, resumeId) }
	val state by viewModel.state.collectAsStateWithLifecycle()

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text("Análise da IA") },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
					}
				},
			)
		},
	) { spacing ->
		val modifier = Modifier.padding(spacing)
		when (val current = state) {
			AtsAnalysisUiState.Opening -> Loading("Buscando a última análise…", modifier)
			AtsAnalysisUiState.Analyzing -> Loading(
				"A IA está lendo o seu currículo como um sistema de triagem. Isso pode levar até um minuto.",
				modifier,
			)
			is AtsAnalysisUiState.Failed -> ErrorMessage(current.message.asString(), onRetry = viewModel::analyze, modifier = modifier)
			AtsAnalysisUiState.NoAnalysis -> Invite(viewModel::analyze, modifier)
			is AtsAnalysisUiState.Ready -> Result(current.result, viewModel::analyze, modifier)
		}
	}
}

@Composable
private fun Invite(onAnalyze: () -> Unit, modifier: Modifier) {
	Column(
		modifier = modifier.fillMaxSize().padding(24.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
		Text("Veja como um ATS lê você", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
		Text(
			"A IA lê o currículo inteiro como um sistema de triagem e dá uma nota de 0 a 100, com o que está bom e o que ajustar primeiro.",
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
		)
		Button(onClick = onAnalyze) { Text("Analisar currículo") }
	}
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Result(result: AtsResult, onAnalyze: () -> Unit, modifier: Modifier) {
	Column(
		modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Card(
			modifier = Modifier.fillMaxWidth(),
			colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
		) {
			Column(
				modifier = Modifier.fillMaxWidth().padding(20.dp),
				horizontalAlignment = Alignment.CenterHorizontally,
				verticalArrangement = Arrangement.spacedBy(4.dp),
			) {
				Text("Nota final", style = MaterialTheme.typography.labelLarge)
				Text(
					"${result.scores.finalScore}",
					style = MaterialTheme.typography.displayMedium,
					fontWeight = FontWeight.Bold,
				)
				Text(
					"Nota ATS ${result.scores.ats} · Completude ${result.scores.completeness}",
					style = MaterialTheme.typography.bodyMedium,
				)
				Text(
					"70% da nota ATS + 30% da completude",
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
				)
			}
		}

		Section("Nota ATS: ${result.scores.ats} de 100") {
			Criterion("Clareza STAR", result.criteria.starClarity)
			Criterion("Resultados mensuráveis", result.criteria.measurableResults)
			Criterion("Palavras-chave e habilidades", result.criteria.keywords)
			Criterion("Coerência com o objetivo", result.criteria.objectiveCoherence)
		}

		Section("Como o ATS te lê") {
			Labeled("Cargo-alvo", result.extracted.targetRole.ifBlank { "Não identificado" })
			Labeled("Tempo de experiência", result.extracted.experienceDuration)
			Text("Habilidades reconhecidas", style = MaterialTheme.typography.labelLarge)
			if (result.extracted.skills.isEmpty()) {
				Text("Nenhuma habilidade reconhecida.", style = MaterialTheme.typography.bodyMedium)
			} else {
				FlowRow(
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalArrangement = Arrangement.spacedBy(4.dp),
				) {
					result.extracted.skills.forEach { SuggestionChip(onClick = {}, label = { Text(it) }) }
				}
			}
		}

		if (result.strengths.isNotEmpty()) {
			Section("Pontos fortes") {
				result.strengths.forEach { Item(Icons.Outlined.CheckCircle, it, MaterialTheme.colorScheme.primary) }
			}
		}

		if (result.alerts.isNotEmpty()) {
			Section("Alertas") {
				result.alerts.forEach { Item(Icons.Outlined.ReportProblem, it, MaterialTheme.colorScheme.error) }
			}
		}

		if (result.adjustments.isNotEmpty()) {
			Section("Ajustes, em ordem de prioridade") {
				result.adjustments.forEachIndexed { index, adjustment ->
					Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
						Text(
							"${index + 1}",
							style = MaterialTheme.typography.titleMedium,
							color = MaterialTheme.colorScheme.primary,
							modifier = Modifier.width(16.dp),
						)
						Column {
							Text(adjustment.target, style = MaterialTheme.typography.labelLarge)
							Text(adjustment.text, style = MaterialTheme.typography.bodyMedium)
						}
					}
				}
			}
		}

		if (result.byExperience.isNotEmpty()) {
			Section("Por experiência") {
				result.byExperience.forEachIndexed { index, comment ->
					if (index > 0) HorizontalDivider()
					Text(comment.title, style = MaterialTheme.typography.labelLarge)
					Text(comment.comment, style = MaterialTheme.typography.bodyMedium)
				}
			}
		}

		OutlinedButton(onClick = onAnalyze, modifier = Modifier.fillMaxWidth()) { Text("Analisar de novo") }
	}
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
	Card(modifier = Modifier.fillMaxWidth()) {
		Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
			Text(title, style = MaterialTheme.typography.titleMedium)
			content()
		}
	}
}

@Composable
private fun Criterion(name: String, value: Int) {
	Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
		Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
			Text(name, style = MaterialTheme.typography.bodyMedium)
			Text("$value/$MAX_PER_CRITERION", style = MaterialTheme.typography.labelLarge)
		}
		LinearProgressIndicator(
			progress = { value / MAX_PER_CRITERION.toFloat() },
			modifier = Modifier.fillMaxWidth(),
		)
	}
}

@Composable
private fun Labeled(label: String, value: String) {
	Column {
		Text(label, style = MaterialTheme.typography.labelLarge)
		Text(value, style = MaterialTheme.typography.bodyMedium)
	}
}

@Composable
private fun Item(icon: ImageVector, text: String, color: Color) {
	Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
		Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
		Text(text, style = MaterialTheme.typography.bodyMedium)
	}
}
