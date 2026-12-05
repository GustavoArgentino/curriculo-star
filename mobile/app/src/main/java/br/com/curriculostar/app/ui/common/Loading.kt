package br.com.curriculostar.app.ui.common

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Loading(text: String, modifier: Modifier = Modifier) {
	CenteredColumn(modifier) {
		CircularProgressIndicator()
		Text(text, style = MaterialTheme.typography.bodyMedium)
	}
}
