package br.com.curriculostar.app.ui.common

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EmptyState(icon: ImageVector, title: String, explanation: String, modifier: Modifier = Modifier) {
	CenteredColumn(modifier, space = 8.dp) {
		Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
		Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
		Text(
			explanation,
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
		)
	}
}
