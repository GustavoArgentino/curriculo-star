package br.com.curriculostar.app.ui.experience

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.asString
import java.time.LocalDate

interface ExperienceCardActions {
	fun toggleExperience(key: Int)
	fun removeExperience(key: Int)
	fun chooseExperienceType(key: Int, type: ExperienceType)
	fun changeExperience(key: Int, field: ExperienceField, value: String)
	fun chooseExperienceStart(key: Int, date: LocalDate)
	fun chooseExperienceEnd(key: Int, date: LocalDate)
	fun markExperienceAsCurrent(key: Int, current: Boolean)
}

private data class StarField(val field: ExperienceField, @StringRes val title: Int, @StringRes val help: Int)

private val STAR_FIELDS = listOf(
	StarField(ExperienceField.SITUATION, R.string.star_situation, R.string.star_situation_question),
	StarField(ExperienceField.TASK, R.string.star_task, R.string.star_task_question),
	StarField(ExperienceField.ACTION, R.string.star_action, R.string.star_action_question),
	StarField(ExperienceField.RESULT, R.string.star_result, R.string.star_result_question),
)

private enum class DateBeingEdited { START, END }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperienceCard(
	number: Int,
	card: ExperienceCardState,
	enabled: Boolean,
	actions: ExperienceCardActions,
	modifier: Modifier = Modifier,
) {
	val form = card.form
	val errors = card.visibleErrors
	var dateBeingEdited by rememberSaveable { mutableStateOf<DateBeingEdited?>(null) }

	OutlinedCard(modifier.fillMaxWidth()) {
		Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth().clickable { actions.toggleExperience(card.key) },
			) {
				Column(Modifier.weight(1f)) {
					Text("Experiência $number", style = MaterialTheme.typography.titleMedium)
					if (!card.expanded) {
						Text(
							form.summary(stringResource(R.string.experience_current)).ifEmpty { "Toque para preencher" },
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
						)
						if (errors.isNotEmpty()) FieldMessage("Revise esta experiência.")
					}
				}
				Icon(
					if (card.expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
					contentDescription = if (card.expanded) "Recolher" else "Expandir",
				)
			}
			if (card.expanded) {
				Text(stringResource(R.string.experience_type), style = MaterialTheme.typography.titleSmall)
				FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					ExperienceType.entries.forEach { type ->
						FilterChip(
							selected = form.type == type,
							onClick = { actions.chooseExperienceType(card.key, type) },
							label = { Text(stringResource(type.labelRes)) },
							enabled = enabled,
						)
					}
				}
				errors[ExperienceField.TYPE]?.let { FieldMessage(it.asString()) }
				LineField(form, errors, ExperienceField.ROLE, stringResource(R.string.experience_role), enabled) {
					actions.changeExperience(card.key, ExperienceField.ROLE, it)
				}
				LineField(form, errors, ExperienceField.ORGANIZATION, stringResource(R.string.experience_organization), enabled) {
					actions.changeExperience(card.key, ExperienceField.ORGANIZATION, it)
				}
				DateField("Início *", form.startDate, errors[ExperienceField.START_DATE], enabled) {
					dateBeingEdited = DateBeingEdited.START
				}
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text(stringResource(R.string.experience_is_current), modifier = Modifier.weight(1f))
					Switch(
						checked = form.current,
						onCheckedChange = { actions.markExperienceAsCurrent(card.key, it) },
						enabled = enabled,
					)
				}
				if (form.current) {
					errors[ExperienceField.END_DATE]?.let { FieldMessage(it.asString()) }
				} else {
					DateField("Fim *", form.endDate, errors[ExperienceField.END_DATE], enabled) {
						dateBeingEdited = DateBeingEdited.END
					}
				}
				STAR_FIELDS.forEach { star ->
					StarTextField(form, errors, star, enabled) { actions.changeExperience(card.key, star.field, it) }
				}
				TextButton(
					onClick = { actions.removeExperience(card.key) },
					enabled = enabled,
					modifier = Modifier.align(Alignment.End),
				) {
					Text("Remover", color = MaterialTheme.colorScheme.error)
				}
			}
		}
	}

	dateBeingEdited?.let { which ->
		ExperienceDatePicker(
			initial = if (which == DateBeingEdited.START) form.startDate else form.endDate,
			onDismiss = { dateBeingEdited = null },
			onChoose = { date ->
				if (which == DateBeingEdited.START) actions.chooseExperienceStart(card.key, date)
				else actions.chooseExperienceEnd(card.key, date)
				dateBeingEdited = null
			},
		)
	}
}

@Composable
private fun LineField(
	form: ExperienceForm,
	errors: Map<ExperienceField, UiText>,
	field: ExperienceField,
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
		supportingText = { Text(errors[field]?.asString().orEmpty()) },
		keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun StarTextField(
	form: ExperienceForm,
	errors: Map<ExperienceField, UiText>,
	star: StarField,
	enabled: Boolean,
	onChange: (String) -> Unit,
) {
	val value = form.value(star.field)
	val error = errors[star.field]
	OutlinedTextField(
		value = value,
		onValueChange = onChange,
		label = { Text(stringResource(star.title)) },
		isError = error != null,
		enabled = enabled,
		minLines = 3,
		supportingText = {
			Row(Modifier.fillMaxWidth()) {
				Text(error?.asString() ?: stringResource(star.help), modifier = Modifier.weight(1f))
				Text("${value.trim().length}/${star.field.limit}")
			}
		},
		keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun DateField(label: String, date: LocalDate?, error: UiText?, enabled: Boolean, onOpen: () -> Unit) {
	Box {
		OutlinedTextField(
			value = date?.formatted().orEmpty(),
			onValueChange = {},
			readOnly = true,
			label = { Text(label) },
			placeholder = { Text(stringResource(R.string.date_placeholder)) },
			trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
			isError = error != null,
			enabled = enabled,
			supportingText = { Text(error?.asString().orEmpty()) },
			modifier = Modifier.fillMaxWidth(),
		)
		Box(Modifier.matchParentSize().clickable(enabled = enabled, onClick = onOpen))
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExperienceDatePicker(initial: LocalDate?, onDismiss: () -> Unit, onChoose: (LocalDate) -> Unit) {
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

@Composable
private fun FieldMessage(text: String) {
	Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
