package br.com.curriculostar.app.ui.education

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.education.dto.EducationLevel
import br.com.curriculostar.app.ui.common.DateBeingEdited
import br.com.curriculostar.app.ui.common.DateChooser
import br.com.curriculostar.app.ui.common.DateField
import br.com.curriculostar.app.ui.common.monthAndYear

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationCard(
	number: Int,
	card: EducationCardState,
	enabled: Boolean,
	actions: EducationCardActions,
	modifier: Modifier = Modifier,
) {
	val form = card.form
	val errors = card.visibleErrors
	var dateBeingEdited by rememberSaveable { mutableStateOf<DateBeingEdited?>(null) }

	OutlinedCard(modifier.fillMaxWidth()) {
		Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Text(stringResource(R.string.education_number, number), style = MaterialTheme.typography.titleMedium)
			TextLine(form, errors, EducationField.INSTITUTION, stringResource(R.string.education_institution), enabled) {
				actions.changeEducation(card.key, EducationField.INSTITUTION, it)
			}
			TextLine(form, errors, EducationField.COURSE, stringResource(R.string.education_course), enabled) {
				actions.changeEducation(card.key, EducationField.COURSE, it)
			}
			Text(stringResource(R.string.field_level), style = MaterialTheme.typography.titleSmall)
			FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				EducationLevel.entries.forEach { level ->
					FilterChip(
						selected = form.level == level,
						onClick = { actions.chooseEducationLevel(card.key, level) },
						label = { Text(level.label) },
						enabled = enabled,
					)
				}
			}
			errors[EducationField.LEVEL]?.let {
				Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
			}
			DateField(
				label = stringResource(R.string.education_start),
				text = form.startDate?.monthAndYear(),
				error = errors[EducationField.START_DATE],
				enabled = enabled,
				placeholder = stringResource(R.string.placeholder_month_year),
				onClear = { actions.chooseEducationStart(card.key, null) },
			) { dateBeingEdited = DateBeingEdited.START }
			DateField(
				label = stringResource(R.string.education_end),
				text = form.endDate?.monthAndYear(),
				error = errors[EducationField.END_DATE],
				enabled = enabled,
				placeholder = stringResource(R.string.placeholder_month_year),
				onClear = { actions.chooseEducationEnd(card.key, null) },
			) { dateBeingEdited = DateBeingEdited.END }
			TextButton(
				onClick = { actions.removeEducation(card.key) },
				enabled = enabled,
				modifier = Modifier.align(Alignment.End),
			) {
				Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error)
			}
		}
	}

	dateBeingEdited?.let { which ->
		DateChooser(
			initial = if (which == DateBeingEdited.START) form.startDate else form.endDate,
			onDismiss = { dateBeingEdited = null },
			onChoose = { date ->
				val month = date.withDayOfMonth(1)
				if (which == DateBeingEdited.START) actions.chooseEducationStart(card.key, month)
				else actions.chooseEducationEnd(card.key, month)
				dateBeingEdited = null
			},
		)
	}
}

@Composable
private fun TextLine(
	form: EducationForm,
	errors: Map<EducationField, String>,
	field: EducationField,
	label: String,
	enabled: Boolean,
	onChange: (String) -> Unit,
) {
	OutlinedTextField(
		value = form.value(field),
		onValueChange = onChange,
		label = { Text(label) },
		isError = errors[field] != null,
		enabled = enabled,
		singleLine = true,
		supportingText = { Text(errors[field].orEmpty()) },
		keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
		modifier = Modifier.fillMaxWidth(),
	)
}
