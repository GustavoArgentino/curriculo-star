package br.com.curriculostar.app.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.R
import java.time.LocalDate

private val CLEAR_BUTTON_WIDTH = 56.dp

@Composable
fun DateField(
	label: String,
	text: String?,
	error: String?,
	enabled: Boolean,
	placeholder: String = stringResource(R.string.date_placeholder),
	onClear: (() -> Unit)? = null,
	onOpen: () -> Unit,
) {
	Box {
		OutlinedTextField(
			value = text.orEmpty(),
			onValueChange = {},
			readOnly = true,
			label = { Text(label) },
			placeholder = { Text(placeholder) },
			trailingIcon = {
				if (onClear != null && text != null) {
					IconButton(onClick = onClear, enabled = enabled) {
						Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear_field, label))
					}
				} else {
					Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
				}
			},
			isError = error != null,
			enabled = enabled,
			supportingText = { Text(error.orEmpty()) },
			modifier = Modifier.fillMaxWidth(),
		)
		Box(
			Modifier
				.matchParentSize()
				.padding(end = if (onClear != null && text != null) CLEAR_BUTTON_WIDTH else 0.dp)
				.clickable(enabled = enabled, onClick = onOpen),
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateChooser(initial: LocalDate?, onDismiss: () -> Unit, onChoose: (LocalDate) -> Unit) {
	val selector = rememberDatePickerState(initialSelectedDateMillis = (initial ?: LocalDate.now()).toMillisUtc())
	DatePickerDialog(
		onDismissRequest = onDismiss,
		confirmButton = {
			TextButton(onClick = {
				selector.selectedDateMillis?.let { onChoose(dateFromMillisUtc(it)) } ?: onDismiss()
			}) { Text(stringResource(R.string.ok)) }
		},
		dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
	) {
		DatePicker(state = selector)
	}
}
