package br.com.curriculostar.app.ui.course

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CourseCard(
	number: Int,
	card: CourseCardState,
	enabled: Boolean,
	actions: CourseCardActions,
	modifier: Modifier = Modifier,
) {
	val errors = card.visibleErrors
	OutlinedCard(modifier.fillMaxWidth()) {
		Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Text("Curso $number", style = MaterialTheme.typography.titleMedium)
			CourseLine(card, errors, CourseField.NAME, "Nome do curso *", enabled, actions)
			CourseLine(card, errors, CourseField.INSTITUTION, "Instituição", enabled, actions)
			Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				CourseLine(card, errors, CourseField.YEAR, "Ano", enabled, actions, Modifier.weight(1f))
				CourseLine(card, errors, CourseField.HOURS, "Carga horária (h)", enabled, actions, Modifier.weight(1f))
			}
			TextButton(
				onClick = { actions.removeCourse(card.key) },
				enabled = enabled,
				modifier = Modifier.align(Alignment.End),
			) {
				Text("Remover", color = MaterialTheme.colorScheme.error)
			}
		}
	}
}

@Composable
private fun CourseLine(
	card: CourseCardState,
	errors: Map<CourseField, String>,
	field: CourseField,
	label: String,
	enabled: Boolean,
	actions: CourseCardActions,
	modifier: Modifier = Modifier.fillMaxWidth(),
) {
	val numeric = field == CourseField.YEAR || field == CourseField.HOURS
	OutlinedTextField(
		value = card.form.value(field),
		onValueChange = { actions.changeCourse(card.key, field, it) },
		label = { Text(label) },
		isError = errors[field] != null,
		enabled = enabled,
		singleLine = true,
		supportingText = { Text(errors[field].orEmpty()) },
		keyboardOptions = if (numeric) {
			KeyboardOptions(keyboardType = KeyboardType.Number)
		} else {
			KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
		},
		modifier = modifier,
	)
}
