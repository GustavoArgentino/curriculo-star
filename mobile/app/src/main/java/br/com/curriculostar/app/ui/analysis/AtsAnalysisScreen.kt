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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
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
				title = { Text(stringResource(R.string.ats_title)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
					}
				},
			)
		},
	) { spacing ->
		val modifier = Modifier.padding(spacing)
		when (val current = state) {
			AtsAnalysisUiState.Opening -> Loading(stringResource(R.string.ats_loading_latest), modifier)
			AtsAnalysisUiState.Analyzing -> Loading(
				stringResource(R.string.ats_processing),
				modifier,
			)
			is AtsAnalysisUiState.Failed -> ErrorMessage(current.message.asString(), onRetry = viewModel::retry, modifier = modifier)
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
		Text(stringResource(R.string.ats_intro_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
		Text(
			stringResource(R.string.ats_intro_text),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
		)
		Button(onClick = onAnalyze) { Text(stringResource(R.string.action_analyze_resume)) }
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
				Text(stringResource(R.string.ats_final_score), style = MaterialTheme.typography.labelLarge)
				Text(
					"${result.scores.finalScore}",
					style = MaterialTheme.typography.displayMedium,
					fontWeight = FontWeight.Bold,
				)
				Text(
					stringResource(R.string.ats_score_breakdown, result.scores.ats, result.scores.completeness),
					style = MaterialTheme.typography.bodyMedium,
				)
				Text(
					stringResource(R.string.ats_score_formula),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
				)
			}
		}

		Section(stringResource(R.string.ats_score_section, result.scores.ats)) {
			Criterion(stringResource(R.string.ats_criterion_star), result.criteria.starClarity)
			Criterion(stringResource(R.string.ats_criterion_results), result.criteria.measurableResults)
			Criterion(stringResource(R.string.ats_criterion_keywords), result.criteria.keywords)
			Criterion(stringResource(R.string.ats_criterion_objective), result.criteria.objectiveCoherence)
		}

		Section(stringResource(R.string.ats_reading_section)) {
			Labeled(stringResource(R.string.ats_target_role), result.extracted.targetRole.ifBlank { stringResource(R.string.ats_not_identified) })
			Labeled(stringResource(R.string.ats_experience_duration), result.extracted.experienceDuration)
			Text(stringResource(R.string.ats_skills_found), style = MaterialTheme.typography.labelLarge)
			if (result.extracted.skills.isEmpty()) {
				Text(stringResource(R.string.ats_no_skills), style = MaterialTheme.typography.bodyMedium)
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
			Section(stringResource(R.string.section_strengths)) {
				result.strengths.forEach { Item(Icons.Outlined.CheckCircle, it, MaterialTheme.colorScheme.primary) }
			}
		}

		if (result.alerts.isNotEmpty()) {
			Section(stringResource(R.string.ats_alerts)) {
				result.alerts.forEach { Item(Icons.Outlined.ReportProblem, it, MaterialTheme.colorScheme.error) }
			}
		}

		if (result.adjustments.isNotEmpty()) {
			Section(stringResource(R.string.ats_adjustments)) {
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
			Section(stringResource(R.string.ats_by_experience)) {
				result.byExperience.forEachIndexed { index, comment ->
					if (index > 0) HorizontalDivider()
					Text(comment.title, style = MaterialTheme.typography.labelLarge)
					Text(comment.comment, style = MaterialTheme.typography.bodyMedium)
				}
			}
		}

		OutlinedButton(onClick = onAnalyze, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.ats_analyze_again)) }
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
