package br.com.curriculostar.app.ui.experience

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.data.gap.countGaps
import br.com.curriculostar.app.ui.common.DateBeingEdited
import br.com.curriculostar.app.ui.common.DateChooser
import br.com.curriculostar.app.ui.common.DateField
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.asString
import br.com.curriculostar.app.ui.common.formatted
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperienceCard(
	number: Int,
	card: ExperienceCardState,
	enabled: Boolean,
	actions: ExperienceCardActions,
	improvement: ImprovementUiState,
	canImprove: Boolean,
	improvementHint: String?,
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
					Text(stringResource(R.string.experience_number, number), style = MaterialTheme.typography.titleMedium)
					if (!card.expanded) {
						Text(
							form.summary(stringResource(R.string.experience_current)).ifEmpty { stringResource(R.string.experience_tap_to_fill) },
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
						)
						if (errors.isNotEmpty()) FieldMessage(stringResource(R.string.experience_review))
						val gaps = if (form.errors().isEmpty()) countGaps(form.toData()) else 0
						if (gaps > 0) {
							Text(
								if (gaps == 1) stringResource(R.string.experience_one_gap) else stringResource(R.string.experience_gaps, gaps),
								style = MaterialTheme.typography.bodySmall,
								color = MaterialTheme.colorScheme.tertiary,
							)
						}
					}
				}
				Icon(
					if (card.expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
					contentDescription = if (card.expanded) stringResource(R.string.action_collapse) else stringResource(R.string.action_expand),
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
				DateField(stringResource(R.string.experience_start), form.startDate?.formatted(), errors[ExperienceField.START_DATE]?.asString(), enabled) {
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
					DateField(stringResource(R.string.experience_end), form.endDate?.formatted(), errors[ExperienceField.END_DATE]?.asString(), enabled) {
						dateBeingEdited = DateBeingEdited.END
					}
				}
				DescriptionField(form, errors[ExperienceField.DESCRIPTION], enabled) {
					actions.changeExperience(card.key, ExperienceField.DESCRIPTION, it)
				}
				if (card.id != null) {
					ExperienceImprovement(improvement, canImprove, improvementHint) { actions.improveExperience(card.key) }
				}
				TextButton(
					onClick = { actions.removeExperience(card.key) },
					enabled = enabled,
					modifier = Modifier.align(Alignment.End),
				) {
					Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error)
				}
			}
		}
	}

	dateBeingEdited?.let { which ->
		DateChooser(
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
private fun DescriptionField(form: ExperienceForm, error: UiText?, enabled: Boolean, onChange: (String) -> Unit) {
	val value = form.value(ExperienceField.DESCRIPTION)
	OutlinedTextField(
		value = value,
		onValueChange = onChange,
		label = { Text(stringResource(R.string.experience_description)) },
		placeholder = { Text(stringResource(R.string.experience_description_placeholder)) },
		isError = error != null,
		enabled = enabled,
		minLines = 5,
		supportingText = {
			Row(Modifier.fillMaxWidth()) {
				Text(error?.asString() ?: stringResource(R.string.experience_description_example), modifier = Modifier.weight(1f))
				Text("${value.trim().length}/${ExperienceField.DESCRIPTION.limit}")
			}
		},
		keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun FieldMessage(text: String) {
	Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
