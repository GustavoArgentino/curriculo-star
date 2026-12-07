package br.com.curriculostar.app.ui.experience

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.ui.common.asString

@Composable
fun ExperienceImprovement(improvement: ImprovementUiState, canImprove: Boolean, hint: String?, onImprove: () -> Unit) {
	Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
		when (improvement) {
			is ImprovementUiState.Processing -> Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(12.dp),
				modifier = Modifier.padding(vertical = 8.dp),
			) {
				CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
				Text(
					"A IA está reescrevendo esta experiência no formato STAR. Na primeira vez pode levar alguns minutos.",
					style = MaterialTheme.typography.bodySmall,
				)
			}
			else -> {
				if (improvement is ImprovementUiState.Failed) {
					Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
						Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
						Text(
							improvement.message.asString(),
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.error,
						)
					}
				}
				FilledTonalButton(onClick = onImprove, enabled = canImprove, modifier = Modifier.fillMaxWidth()) {
					Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
					Text(
						if (improvement is ImprovementUiState.Failed) "Tentar de novo" else "Melhorar com IA",
						modifier = Modifier.padding(start = 8.dp),
					)
				}
				hint?.let {
					Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
				}
			}
		}
	}
}
