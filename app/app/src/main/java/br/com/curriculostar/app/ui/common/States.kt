package br.com.curriculostar.app.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
private fun CenteredColumn(
	modifier: Modifier,
	space: Dp = 12.dp,
	content: @Composable ColumnScope.() -> Unit,
) {
	Column(
		modifier = modifier.fillMaxWidth().padding(24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(space),
		content = content,
	)
}

@Composable
fun Loading(text: String, modifier: Modifier = Modifier) {
	CenteredColumn(modifier) {
		CircularProgressIndicator()
		Text(text, style = MaterialTheme.typography.bodyMedium)
	}
}

@Composable
fun ErrorMessage(
	message: String,
	onRetry: () -> Unit,
	modifier: Modifier = Modifier,
	icon: ImageVector = Icons.Outlined.CloudOff,
	buttonText: String = "Tentar de novo",
) {
	CenteredColumn(modifier) {
		Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.error)
		Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
		FilledTonalButton(onClick = onRetry) { Text(buttonText) }
	}
}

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
