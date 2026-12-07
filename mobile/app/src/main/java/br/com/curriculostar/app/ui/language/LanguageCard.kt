package br.com.curriculostar.app.ui.language

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.language.dto.LanguageLevel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageCard(
	number: Int,
	card: LanguageCardState,
	enabled: Boolean,
	actions: LanguageCardActions,
	modifier: Modifier = Modifier,
) {
	val errors = card.visibleErrors

	OutlinedCard(modifier.fillMaxWidth()) {
		Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Text(stringResource(R.string.language_number, number), style = MaterialTheme.typography.titleMedium)
			OutlinedTextField(
				value = card.form.name,
				onValueChange = { actions.changeLanguageName(card.key, it) },
				label = { Text(stringResource(R.string.language_name)) },
				placeholder = { Text(stringResource(R.string.language_placeholder)) },
				isError = errors[LanguageField.NAME] != null,
				enabled = enabled,
				singleLine = true,
				supportingText = { Text(errors[LanguageField.NAME].orEmpty()) },
				keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
				modifier = Modifier.fillMaxWidth(),
			)
			Text(stringResource(R.string.field_level), style = MaterialTheme.typography.titleSmall)
			FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				LanguageLevel.entries.forEach { level ->
					FilterChip(
						selected = card.form.level == level,
						onClick = { actions.chooseLanguageLevel(card.key, level) },
						label = { Text(level.label) },
						enabled = enabled,
					)
				}
			}
			errors[LanguageField.LEVEL]?.let {
				Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
			}
			TextButton(
				onClick = { actions.removeLanguage(card.key) },
				enabled = enabled,
				modifier = Modifier.align(Alignment.End),
			) {
				Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error)
			}
		}
	}
}
