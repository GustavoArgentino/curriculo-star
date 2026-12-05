package br.com.curriculostar.app.ui.experience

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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.data.experience.dto.ExperienceType
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString
import java.time.LocalDate

private data class StarField(val field: ExperienceField, val title: String, val question: String)

private val STAR_FIELDS = listOf(
	StarField(ExperienceField.SITUATION, "Situação", "Qual era o contexto? Onde e quando aconteceu?"),
	StarField(ExperienceField.TASK, "Tarefa", "Qual era o seu desafio ou responsabilidade?"),
	StarField(ExperienceField.ACTION, "Ação", "O que você fez, passo a passo?"),
	StarField(ExperienceField.RESULT, "Resultado", "O que mudou? Use números sempre que puder."),
)

private enum class DateBeingEdited { START, END }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExperienceScreen(resumeId: String, experienceId: String?, onBack: () -> Unit) {
	val viewModel = appViewModel { ExperienceEditorViewModel(it.experienceRepository, it.analysisRepository, resumeId, experienceId) }
	val state by viewModel.state.collectAsStateWithLifecycle()
	var dateBeingEdited by rememberSaveable { mutableStateOf<DateBeingEdited?>(null) }
	val form = state.form
	val errors = state.visibleErrors
	val enabled = !state.saving

	LaunchedEffect(state.saved) { if (state.saved) onBack() }

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(if (viewModel.editing) "Editar experiência" else "Nova experiência") },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
					}
				},
			)
		},
	) { spacing ->
		when {
			state.loading -> Loading("Carregando a experiência…", Modifier.padding(spacing))
			state.notFound -> ErrorMessage(
				"Esta experiência não foi encontrada. Ela pode ter sido excluída.",
				onRetry = onBack,
				buttonText = "Voltar",
				modifier = Modifier.padding(spacing),
			)
			state.loadError != null -> ErrorMessage(
				state.loadError?.asString().orEmpty(),
				onRetry = viewModel::load,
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
				Text("Tipo *", style = MaterialTheme.typography.titleSmall)
				FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					ExperienceType.entries.forEach { type ->
						FilterChip(
							selected = form.type == type,
							onClick = { viewModel.chooseType(type) },
							label = { Text(type.label) },
							enabled = enabled,
						)
					}
				}
				errors[ExperienceField.TYPE]?.let { FieldMessage(it) }

				TextField(
					value = form.value(ExperienceField.ORGANIZATION),
					label = "Organização *",
					error = errors[ExperienceField.ORGANIZATION],
					enabled = enabled,
					onChange = { viewModel.change(ExperienceField.ORGANIZATION, it) },
				)
				TextField(
					value = form.value(ExperienceField.ROLE),
					label = "Cargo ou papel",
					error = errors[ExperienceField.ROLE],
					enabled = enabled,
					onChange = { viewModel.change(ExperienceField.ROLE, it) },
				)

				DateField(
					label = "Data de início *",
					data = form.startDate,
					error = errors[ExperienceField.START_DATE],
					enabled = enabled,
					onOpen = { dateBeingEdited = DateBeingEdited.START },
				)
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text("Ainda faço isso (atual)", modifier = Modifier.weight(1f))
					Switch(checked = form.current, onCheckedChange = viewModel::markAsCurrent, enabled = enabled)
				}
				if (!form.current) {
					DateField(
						label = "Data de fim *",
						data = form.endDate,
						error = errors[ExperienceField.END_DATE],
						enabled = enabled,
						onOpen = { dateBeingEdited = DateBeingEdited.END },
					)
				} else {
					errors[ExperienceField.END_DATE]?.let { FieldMessage(it) }
				}

				HorizontalDivider(Modifier.padding(vertical = 8.dp))
				Text("Formato STAR", style = MaterialTheme.typography.titleMedium)
				Text(
					"Conte a experiência em quatro partes. Você pode deixar alguma em branco e completar depois.",
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				ImprovementPanel(
					state = state,
					onImprove = viewModel::improveWithAi,
					onAccept = viewModel::acceptSuggestion,
					onAcceptAll = viewModel::acceptAll,
					onDiscard = viewModel::discardSuggestion,
					onComplete = viewModel::completeSuggestion,
				)
				STAR_FIELDS.forEach { star ->
					val value = form.value(star.field)
					OutlinedTextField(
						value = value,
						onValueChange = { viewModel.change(star.field, it) },
						label = { Text(star.title) },
						placeholder = { Text(star.question) },
						isError = errors[star.field] != null,
						enabled = enabled,
						minLines = 3,
						supportingText = {
							Row(Modifier.fillMaxWidth()) {
								Text(errors[star.field].orEmpty(), modifier = Modifier.weight(1f))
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
					onClick = viewModel::save,
					enabled = state.canSave,
					modifier = Modifier.fillMaxWidth().height(52.dp),
				) {
					if (state.saving) {
						CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
						Spacer(Modifier.size(12.dp))
						Text("Salvando…")
					} else {
						Text("Salvar experiência")
					}
				}
				if (!state.canSave && !state.saving) {
					Text(
						"Escolha o tipo, informe a organização e a data de início para salvar.",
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
						if (which == DateBeingEdited.START) viewModel.chooseStartDate(data) else viewModel.chooseEndDate(data)
					}
					dateBeingEdited = null
				}) { Text("OK") }
			},
			dismissButton = { TextButton(onClick = { dateBeingEdited = null }) { Text("Cancelar") } },
		) {
			DatePicker(state = selector)
		}
	}
}

@Composable
private fun TextField(
	value: String,
	label: String,
	error: String?,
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
		supportingText = { Text(error.orEmpty()) },
		keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun DateField(label: String, data: LocalDate?, error: String?, enabled: Boolean, onOpen: () -> Unit) {
	Box {
		OutlinedTextField(
			value = data?.formatted().orEmpty(),
			onValueChange = {},
			readOnly = true,
			label = { Text(label) },
			placeholder = { Text("dd/mm/aaaa") },
			trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
			isError = error != null,
			enabled = enabled,
			supportingText = { Text(error.orEmpty()) },
			modifier = Modifier.fillMaxWidth(),
		)
		Box(Modifier.matchParentSize().clickable(enabled = enabled, onClick = onOpen))
	}
}

@Composable
private fun FieldMessage(text: String) {
	Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
