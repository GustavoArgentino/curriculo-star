package br.com.curriculostar.app.ui.experience

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString
import java.time.LocalDate

private data class StarField(val field: ExperienceField, @StringRes val title: Int, @StringRes val question: Int)

private val STAR_FIELDS = listOf(
	StarField(ExperienceField.SITUATION, R.string.star_situation, R.string.star_situation_question),
	StarField(ExperienceField.TASK, R.string.star_task, R.string.star_task_question),
	StarField(ExperienceField.ACTION, R.string.star_action, R.string.star_action_question),
	StarField(ExperienceField.RESULT, R.string.star_result, R.string.star_result_question),
)

private enum class DateBeingEdited { START, END }

@Composable
fun ExperienceScreen(resumeId: String, experienceId: String?, onBack: () -> Unit) {
	val viewModel = appViewModel {
		ExperienceEditorViewModel(it.experienceRepository, it.analysisRepository, resumeId, experienceId)
	}
	val state by viewModel.state.collectAsStateWithLifecycle()

	LaunchedEffect(state.saved) { if (state.saved) onBack() }

	ExperienceContent(state = state, editing = viewModel.editing, actions = viewModel, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExperienceContent(
	state: ExperienceEditorUiState,
	editing: Boolean,
	actions: ExperienceEditorActions,
	onBack: () -> Unit,
) {
	var dateBeingEdited by rememberSaveable { mutableStateOf<DateBeingEdited?>(null) }
	val form = state.form
	val errors = state.visibleErrors
	val enabled = !state.saving

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(if (editing) R.string.experience_edit_title else R.string.experience_new)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
					}
				},
			)
		},
	) { spacing ->
		when {
			state.loading -> Loading(stringResource(R.string.experience_loading), Modifier.padding(spacing))
			state.notFound -> ErrorMessage(
				stringResource(R.string.experience_not_found),
				onRetry = onBack,
				buttonText = stringResource(R.string.back),
				modifier = Modifier.padding(spacing),
			)
			state.loadError != null -> ErrorMessage(
				state.loadError?.asString().orEmpty(),
				onRetry = actions::load,
				modifier = Modifier.padding(spacing),
			)
			else -> Column(
				modifier = Modifier
					.fillMaxSize()
					.padding(spacing)
					.imePadding()
					.verticalScroll(rememberScrollState())
					.padding(16.dp),
				verticalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Text(stringResource(R.string.experience_type), style = MaterialTheme.typography.titleSmall)
				FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					ExperienceType.entries.forEach { type ->
						FilterChip(
							selected = form.type == type,
							onClick = { actions.chooseType(type) },
							label = { Text(stringResource(type.labelRes)) },
							enabled = enabled,
						)
					}
				}
				errors[ExperienceField.TYPE]?.let { FieldMessage(it.asString()) }

				TextField(
					value = form.value(ExperienceField.ORGANIZATION),
					label = stringResource(R.string.experience_organization),
					error = errors[ExperienceField.ORGANIZATION],
					enabled = enabled,
					onChange = { actions.change(ExperienceField.ORGANIZATION, it) },
				)
				TextField(
					value = form.value(ExperienceField.ROLE),
					label = stringResource(R.string.experience_role),
					error = errors[ExperienceField.ROLE],
					enabled = enabled,
					onChange = { actions.change(ExperienceField.ROLE, it) },
				)

				DateField(
					label = stringResource(R.string.experience_start_date),
					data = form.startDate,
					error = errors[ExperienceField.START_DATE],
					enabled = enabled,
					onOpen = { dateBeingEdited = DateBeingEdited.START },
				)
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text(stringResource(R.string.experience_is_current), modifier = Modifier.weight(1f))
					Switch(checked = form.current, onCheckedChange = actions::markAsCurrent, enabled = enabled)
				}
				if (!form.current) {
					DateField(
						label = stringResource(R.string.experience_end_date),
						data = form.endDate,
						error = errors[ExperienceField.END_DATE],
						enabled = enabled,
						onOpen = { dateBeingEdited = DateBeingEdited.END },
					)
				} else {
					errors[ExperienceField.END_DATE]?.let { FieldMessage(it.asString()) }
				}

				HorizontalDivider(Modifier.padding(vertical = 8.dp))
				Text(stringResource(R.string.star_title), style = MaterialTheme.typography.titleMedium)
				Text(
					stringResource(R.string.star_hint),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				ImprovementPanel(
					state = state,
					onImprove = actions::improveWithAi,
					onAccept = actions::acceptSuggestion,
					onAcceptAll = actions::acceptAll,
					onDiscard = actions::discardSuggestion,
					onComplete = actions::completeSuggestion,
				)
				STAR_FIELDS.forEach { star ->
					val value = form.value(star.field)
					OutlinedTextField(
						value = value,
						onValueChange = { actions.change(star.field, it) },
						label = { Text(stringResource(star.title)) },
						placeholder = { Text(stringResource(star.question)) },
						isError = errors[star.field] != null,
						enabled = enabled,
						minLines = 3,
						supportingText = {
							Row(Modifier.fillMaxWidth()) {
								Text(errors[star.field]?.asString().orEmpty(), modifier = Modifier.weight(1f))
								Text("${value.trim().length}/${star.field.limit}")
							}
						},
						keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
						modifier = Modifier.fillMaxWidth(),
					)
				}

				state.saveError?.asString()?.let {
					Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
				}
				Spacer(Modifier.height(8.dp))
				Button(
					onClick = actions::save,
					enabled = state.canSave,
					modifier = Modifier.fillMaxWidth().height(52.dp),
				) {
					if (state.saving) {
						CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
						Spacer(Modifier.size(12.dp))
						Text(stringResource(R.string.saving))
					} else {
						Text(stringResource(R.string.experience_save))
					}
				}
				if (!state.canSave && !state.saving) {
					Text(
						stringResource(R.string.experience_save_hint),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.align(Alignment.CenterHorizontally),
					)
				}
			}
		}
	}

	dateBeingEdited?.let { which ->
		val initial = if (which == DateBeingEdited.START) form.startDate else form.endDate
		val selector = rememberDatePickerState(initialSelectedDateMillis = (initial ?: LocalDate.now()).toMillisUtc())
		DatePickerDialog(
			onDismissRequest = { dateBeingEdited = null },
			confirmButton = {
				TextButton(onClick = {
					selector.selectedDateMillis?.let { millis ->
						val data = dateFromMillisUtc(millis)
						if (which == DateBeingEdited.START) actions.chooseStartDate(data) else actions.chooseEndDate(data)
					}
					dateBeingEdited = null
				}) { Text(stringResource(R.string.ok)) }
			},
			dismissButton = { TextButton(onClick = { dateBeingEdited = null }) { Text(stringResource(R.string.cancel)) } },
		) {
			DatePicker(state = selector)
		}
	}
}

@Composable
private fun TextField(
	value: String,
	label: String,
	error: UiText?,
	enabled: Boolean,
	onChange: (String) -> Unit,
) {
	OutlinedTextField(
		value = value,
		onValueChange = onChange,
		label = { Text(label) },
		isError = error != null,
		enabled = enabled,
		singleLine = true,
		supportingText = { Text(error?.asString().orEmpty()) },
		keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun DateField(label: String, data: LocalDate?, error: UiText?, enabled: Boolean, onOpen: () -> Unit) {
	Box {
		OutlinedTextField(
			value = data?.formatted().orEmpty(),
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

@Composable
private fun FieldMessage(text: String) {
	Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
