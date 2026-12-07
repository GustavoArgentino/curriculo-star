package br.com.curriculostar.app.ui.experience

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImprovementSheet(suggested: ImprovementUiState.Suggested, onAccept: () -> Unit, onDiscard: () -> Unit) {
	ModalBottomSheet(
		onDismissRequest = onDiscard,
		sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 24.dp)
				.padding(bottom = 24.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
				Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
				Text(stringResource(R.string.improvement_title), style = MaterialTheme.typography.titleLarge)
			}
			Text(
				stringResource(R.string.improvement_explanation),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
			HorizontalDivider()
			Text(stringResource(R.string.improvement_your_text), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
			Text(suggested.original.ifBlank { stringResource(R.string.improvement_empty) }, style = MaterialTheme.typography.bodyMedium)
			HorizontalDivider()
			Text(stringResource(R.string.improvement_suggestion), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
			Text(suggested.suggestion, style = MaterialTheme.typography.bodyMedium)
			Text(
				stringResource(R.string.improvement_save_hint),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
			Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
				OutlinedButton(onClick = onDiscard, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_discard)) }
				Button(onClick = onAccept, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.improvement_accept)) }
			}
		}
	}
}
