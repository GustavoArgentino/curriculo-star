package br.com.curriculostar.app.ui.resumes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString
import br.com.curriculostar.app.ui.course.CourseCard
import br.com.curriculostar.app.ui.education.EducationCard
import br.com.curriculostar.app.ui.experience.ExperienceCard
import br.com.curriculostar.app.ui.experience.ImprovementSheet
import br.com.curriculostar.app.ui.experience.ImprovementUiState
import br.com.curriculostar.app.ui.language.LanguageCard
import br.com.curriculostar.app.ui.pdf.GeneratePdfViewModel
import br.com.curriculostar.app.ui.pdf.PdfControls

private data class FieldConfiguration(
	val field: ResumeField,
	val label: String,
	val keyboard: KeyboardType = KeyboardType.Text,
	val lines: Int = 1,
	val capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
)

private val FIELDS = listOf(
	FieldConfiguration(ResumeField.TITLE, "Título do currículo *"),
	FieldConfiguration(ResumeField.FULL_NAME, "Nome completo *", capitalization = KeyboardCapitalization.Words),
	FieldConfiguration(ResumeField.EMAIL, "E-mail *", KeyboardType.Email, capitalization = KeyboardCapitalization.None),
	FieldConfiguration(ResumeField.PHONE, "Telefone", KeyboardType.Phone),
	FieldConfiguration(ResumeField.CITY, "Cidade", capitalization = KeyboardCapitalization.Words),
	FieldConfiguration(ResumeField.LINKEDIN, "LinkedIn (opcional)", KeyboardType.Uri, capitalization = KeyboardCapitalization.None),
	FieldConfiguration(ResumeField.OBJECTIVE, "Objetivo", lines = 3),
)

@Composable
fun ResumeEditorScreen(
	resumeId: String?,
	focusedExperienceId: String?,
	onBack: () -> Unit,
	onAnalyze: (resumeId: String) -> Unit,
) {
	val viewModel = appViewModel { ResumeEditorViewModel(it.resumeRepository, it.analysisRepository, resumeId, focusedExperienceId) }
	val pdf = appViewModel { GeneratePdfViewModel(it.resumeRepository, it.pdfRepository) }
	PdfControls(pdf, onOpenGap = { _, gap -> gap.experienceId?.let(viewModel::expandExperience) })
	val state by viewModel.state.collectAsStateWithLifecycle()
	var askingToDiscard by rememberSaveable { mutableStateOf(false) }
	val leave = { if (state.hasUnsavedChanges && !state.saved) askingToDiscard = true else onBack() }

	LaunchedEffect(state.saved) { if (state.saved) onBack() }
	BackHandler(onBack = leave)

	ResumeEditorContent(
		state = state,
		resumeId = resumeId,
		actions = viewModel,
		onBack = leave,
		onAnalyze = onAnalyze,
		onGeneratePdf = pdf::generate,
	)

	if (askingToDiscard) {
		AlertDialog(
			onDismissRequest = { askingToDiscard = false },
			title = { Text("Descartar alterações?") },
			text = { Text("As alterações feitas neste currículo ainda não foram salvas.") },
			confirmButton = {
				TextButton(onClick = {
					askingToDiscard = false
					onBack()
				}) { Text("Descartar") }
			},
			dismissButton = { TextButton(onClick = { askingToDiscard = false }) { Text("Continuar editando") } },
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResumeEditorContent(
	state: ResumeEditorUiState,
	resumeId: String?,
	actions: ResumeEditorActions,
	onBack: () -> Unit,
	onAnalyze: (resumeId: String) -> Unit,
	onGeneratePdf: (resumeId: String) -> Unit,
) {
	var newSkill by rememberSaveable { mutableStateOf("") }
	(state.improvement as? ImprovementUiState.Suggested)?.let { suggested ->
		ImprovementSheet(suggested, onAccept = actions::acceptImprovement, onDiscard = actions::discardImprovement)
	}

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(if (resumeId != null) "Editar currículo" else "Novo currículo") },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
					}
				},
				actions = {
					if (resumeId != null) {
						IconButton(onClick = { onGeneratePdf(resumeId) }) {
							Icon(Icons.Outlined.PictureAsPdf, contentDescription = "Gerar PDF")
						}
					}
				},
			)
		},
	) { spacing ->
		when {
			state.loading -> Loading("Carregando o currículo…", Modifier.padding(spacing))
			state.notFound -> ErrorMessage(
				"Este currículo não foi encontrado. Ele pode ter sido excluído.",
				onRetry = onBack,
				buttonText = "Voltar",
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
				if (resumeId != null) {
					FilledTonalButton(onClick = { onAnalyze(resumeId) }, modifier = Modifier.fillMaxWidth()) {
						Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
						Spacer(Modifier.width(8.dp))
						Text("Analisar currículo")
					}
				}
				FIELDS.forEach { configuration ->
					val value = state.form.value(configuration.field)
					val error = state.visibleErrors[configuration.field]
					OutlinedTextField(
						value = value,
						onValueChange = { actions.change(configuration.field, it) },
						label = { Text(configuration.label) },
						isError = error != null,
						enabled = !state.saving,
						supportingText = {
							Row(Modifier.fillMaxWidth()) {
								Text(error.orEmpty(), modifier = Modifier.weight(1f))
								if (configuration.field.showCounter) {
									Text("${value.length}/${configuration.field.limit}")
								}
							}
						},
						singleLine = configuration.lines == 1,
						minLines = configuration.lines,
						keyboardOptions = KeyboardOptions(
							keyboardType = configuration.keyboard,
							capitalization = configuration.capitalization,
							imeAction = if (configuration.lines == 1) ImeAction.Next else ImeAction.Default,
						),
						modifier = Modifier.fillMaxWidth(),
					)
				}

				Text("Formação", style = MaterialTheme.typography.titleMedium)
				Text(
					"Adicione a escola, o curso técnico ou a faculdade, mesmo que ainda esteja cursando.",
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				state.educations.forEachIndexed { index, card ->
					key(card.key) {
						EducationCard(number = index + 1, card = card, enabled = !state.saving, actions = actions)
					}
				}
				OutlinedButton(
					onClick = actions::addEducation,
					enabled = state.canAddEducation,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text("Adicionar formação")
				}
				if (state.educations.size >= EDUCATIONS_LIMIT) {
					Text(
						"Você chegou ao limite de $EDUCATIONS_LIMIT formações.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}

				Text("Idiomas", style = MaterialTheme.typography.titleMedium)
				state.languages.forEachIndexed { index, card ->
					key(card.key) {
						LanguageCard(number = index + 1, card = card, enabled = !state.saving, actions = actions)
					}
				}
				OutlinedButton(
					onClick = actions::addLanguage,
					enabled = state.canAddLanguage,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text("Adicionar idioma")
				}
				if (state.languages.size >= LANGUAGES_LIMIT) {
					Text(
						"Você chegou ao limite de $LANGUAGES_LIMIT idiomas.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}

				Text("Cursos e certificados", style = MaterialTheme.typography.titleMedium)
				Text(
					"Cursos online, oficinas e certificados também contam.",
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				state.courses.forEachIndexed { index, card ->
					key(card.key) {
						CourseCard(number = index + 1, card = card, enabled = !state.saving, actions = actions)
					}
				}
				OutlinedButton(
					onClick = actions::addCourse,
					enabled = state.canAddCourse,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text("Adicionar curso")
				}
				if (state.courses.size >= COURSES_LIMIT) {
					Text(
						"Você chegou ao limite de $COURSES_LIMIT cursos.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}

				Text("Habilidades", style = MaterialTheme.typography.titleMedium)
				Text(
					"Adicione uma por vez, como \"Excel\" ou \"Atendimento ao cliente\". Elas ajudam na compatibilidade com as vagas.",
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				val add = {
					if (actions.addSkill(newSkill)) newSkill = ""
				}
				OutlinedTextField(
					value = newSkill,
					onValueChange = { newSkill = it },
					label = { Text("Nova habilidade") },
					isError = state.skillError != null,
					enabled = !state.saving,
					supportingText = {
						Row(Modifier.fillMaxWidth()) {
							Text(state.skillError.orEmpty(), modifier = Modifier.weight(1f))
							Text("${state.form.skills.size}/$SKILLS_LIMIT")
						}
					},
					singleLine = true,
					trailingIcon = {
						IconButton(onClick = add) { Icon(Icons.Rounded.Add, contentDescription = "Adicionar habilidade") }
					},
					keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
					keyboardActions = KeyboardActions(onDone = { add() }),
					modifier = Modifier.fillMaxWidth(),
				)
				FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					state.form.skills.forEach { skill ->
						InputChip(
							selected = false,
							onClick = { actions.removeSkill(skill) },
							label = { Text(skill) },
							trailingIcon = {
								Icon(Icons.Rounded.Close, contentDescription = "Remover $skill", Modifier.size(18.dp))
							},
						)
					}
				}
				if (state.skillSuggestions.isNotEmpty()) {
					Text(
						"Sugestões para o primeiro emprego. Toque para adicionar:",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
					FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
						state.skillSuggestions.forEach { suggestion ->
							SuggestionChip(
								onClick = { actions.addSkill(suggestion) },
								label = { Text(suggestion) },
								icon = { Icon(Icons.Rounded.Add, contentDescription = null, Modifier.size(18.dp)) },
								enabled = !state.saving,
							)
						}
					}
				}

				Text("Experiências", style = MaterialTheme.typography.titleMedium)
				NoFormalExperienceOption(
					marked = state.form.noFormalExperience,
					enabled = state.canMarkNoFormalExperience,
					hint = if (state.experiences.isEmpty()) null else "Remova as experiências para marcar esta opção.",
					onChange = actions::markNoFormalExperience,
				)
				if (state.showsExperiences) {
					Text(
						"Adicione onde você trabalhou, estagiou, estudou em projetos ou foi voluntário.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
					state.experiences.forEachIndexed { index, card ->
						key(card.key) {
							ExperienceCard(
								number = index + 1,
								card = card,
								enabled = !state.saving,
								actions = actions,
								improvement = state.improvement.takeIf { it.experienceKey == card.key } ?: ImprovementUiState.Idle,
								canImprove = state.canImprove(card),
								improvementHint = state.improvementHint(card),
							)
						}
					}
				}
				OutlinedButton(
					onClick = actions::addExperience,
					enabled = state.canAddExperience,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text("Adicionar experiência")
				}
				if (state.experiences.size >= EXPERIENCES_LIMIT) {
					Text(
						"Você chegou ao limite de $EXPERIENCES_LIMIT experiências.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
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
						Text("Salvando…")
					} else {
						Text("Salvar")
					}
				}
				if (!state.canSave && !state.saving) {
					Text(
						"Preencha título, nome completo, um e-mail válido e revise a formação e as experiências para salvar.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.align(Alignment.CenterHorizontally),
					)
				}
			}
		}
	}
}

@Composable
private fun NoFormalExperienceOption(
	marked: Boolean,
	enabled: Boolean,
	hint: String?,
	onChange: (Boolean) -> Unit,
) {
	Column {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			modifier = Modifier
				.fillMaxWidth()
				.toggleable(value = marked, enabled = enabled, role = Role.Checkbox, onValueChange = onChange),
		) {
			Checkbox(checked = marked, onCheckedChange = null, enabled = enabled)
			Spacer(Modifier.width(8.dp))
			Text("Ainda não tenho experiência formal", style = MaterialTheme.typography.bodyLarge)
		}
		hint?.let {
			Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
	}
}
