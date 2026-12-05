package br.com.curriculostar.app.ui.jobs

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow

private const val COLLAPSED_LINES = 8

@Composable
fun JobDescription(description: String?) {
	if (description.isNullOrBlank()) {
		Text("A fonte não enviou a descrição desta vaga.", style = MaterialTheme.typography.bodyMedium)
		return
	}
	var expanded by rememberSaveable { mutableStateOf(false) }
	var overflows by rememberSaveable { mutableStateOf(false) }
	Column {
		Text(
			description,
			style = MaterialTheme.typography.bodyMedium,
			maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_LINES,
			overflow = TextOverflow.Ellipsis,
			onTextLayout = { layout -> if (!expanded) overflows = layout.hasVisualOverflow },
		)
		if (overflows) {
			TextButton(onClick = { expanded = !expanded }) {
				Text(if (expanded) "Ver menos" else "Ver mais")
			}
		}
	}
}
