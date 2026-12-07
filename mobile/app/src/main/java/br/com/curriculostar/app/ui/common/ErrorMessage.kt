package br.com.curriculostar.app.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import br.com.curriculostar.app.R

@Composable
fun ErrorMessage(
	message: String,
	onRetry: () -> Unit,
	modifier: Modifier = Modifier,
	icon: ImageVector = Icons.Outlined.CloudOff,
	buttonText: String = stringResource(R.string.retry),
) {
	CenteredColumn(modifier) {
		Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.error)
		Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
		FilledTonalButton(onClick = onRetry) { Text(buttonText) }
	}
}
