package br.com.curriculostar.app.ui.resumes

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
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
	@StringRes val label: Int,
	val keyboard: KeyboardType = KeyboardType.Text,
	val lines: Int = 1,
	val capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
)

private val FIELDS = listOf(
	FieldConfiguration(ResumeField.TITLE, R.string.resume_field_title),
	FieldConfiguration(ResumeField.FULL_NAME, R.string.resume_field_full_name, capitalization = KeyboardCapitalization.Words),
	FieldConfiguration(ResumeField.EMAIL, R.string.resume_field_email, KeyboardType.Email, capitalization = KeyboardCapitalization.None),
	FieldConfiguration(ResumeField.PHONE, R.string.resume_field_phone, KeyboardType.Phone),
	FieldConfiguration(ResumeField.CITY, R.string.resume_field_city, capitalization = KeyboardCapitalization.Words),
	FieldConfiguration(ResumeField.LINKEDIN, R.string.resume_field_linkedin, KeyboardType.Uri, capitalization = KeyboardCapitalization.None),
	FieldConfiguration(ResumeField.OBJECTIVE, R.string.resume_field_objective, lines = 3),
)

@Composable
fun ResumeEditorScreen(
	resumeId: String?,
	focusedCardId: String?,
	onBack: () -> Unit,
	onAnalyze: (resumeId: String) -> Unit,
) {
	val viewModel = appViewModel { ResumeEditorViewModel(it.resumeRepository, it.analysisRepository, resumeId, focusedCardId) }
	val pdf = appViewModel { GeneratePdfViewModel(it.resumeRepository, it.pdfRepository) }
	PdfControls(pdf, onOpenGap = { _, gap -> gap.cardId?.let(viewModel::focusCard) })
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
			title = { Text(stringResource(R.string.editor_discard_title)) },
			text = { Text(stringResource(R.string.editor_discard_text)) },
			confirmButton = {
				TextButton(onClick = {
					askingToDiscard = false
					onBack()
				}) { Text(stringResource(R.string.action_discard)) }
			},
			dismissButton = { TextButton(onClick = { askingToDiscard = false }) { Text(stringResource(R.string.editor_keep_editing)) } },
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
				title = { Text(if (resumeId != null) stringResource(R.string.resume_edit_title) else stringResource(R.string.resume_new)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
					}
				},
				actions = {
					if (resumeId != null) {
						IconButton(onClick = { onGeneratePdf(resumeId) }) {
							Icon(Icons.Outlined.PictureAsPdf, contentDescription = stringResource(R.string.resume_generate_pdf))
						}
					}
				},
			)
		},
	) { spacing ->
		when {
			state.loading -> Loading(stringResource(R.string.resume_loading), Modifier.padding(spacing))
			state.notFound -> ErrorMessage(
				stringResource(R.string.resume_not_found),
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
				if (resumeId != null) {
					FilledTonalButton(onClick = { onAnalyze(resumeId) }, modifier = Modifier.fillMaxWidth()) {
						Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
						Spacer(Modifier.width(8.dp))
						Text(stringResource(R.string.action_analyze_resume))
					}
				}
				FIELDS.forEach { configuration ->
					val value = state.form.value(configuration.field)
					val error = state.visibleErrors[configuration.field]
					OutlinedTextField(
						value = value,
						onValueChange = { actions.change(configuration.field, it) },
						label = { Text(stringResource(configuration.label)) },
						isError = error != null,
						enabled = !state.saving,
						supportingText = {
							Row(Modifier.fillMaxWidth()) {
								Text(error?.asString().orEmpty(), modifier = Modifier.weight(1f))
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

				Text(stringResource(R.string.educations_title), style = MaterialTheme.typography.titleMedium)
				Text(
					stringResource(R.string.editor_education_hint),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				state.educations.forEachIndexed { index, card ->
					key(card.key) {
						FocusTarget(focused = card.key == state.focusedCardKey, onFocused = actions::cardFocused) {
							EducationCard(number = index + 1, card = card, enabled = !state.saving, actions = actions)
						}
					}
				}
				OutlinedButton(
					onClick = actions::addEducation,
					enabled = state.canAddEducation,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text(stringResource(R.string.editor_add_education))
				}
				if (state.educations.size >= EDUCATIONS_LIMIT) {
					Text(
						stringResource(R.string.editor_education_limit, EDUCATIONS_LIMIT),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}

				Text(stringResource(R.string.experiences_title), style = MaterialTheme.typography.titleMedium)
				NoFormalExperienceOption(
					marked = state.form.noFormalExperience,
					enabled = state.canMarkNoFormalExperience,
					hint = if (state.experiences.isEmpty()) null else stringResource(R.string.editor_no_experience_hint),
					onChange = actions::markNoFormalExperience,
				)
				if (state.showsExperiences) {
					Text(
						stringResource(R.string.editor_experience_hint),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
					state.experiences.forEachIndexed { index, card ->
						key(card.key) {
							FocusTarget(focused = card.key == state.focusedCardKey, onFocused = actions::cardFocused) {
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
				}
				OutlinedButton(
					onClick = actions::addExperience,
					enabled = state.canAddExperience,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text(stringResource(R.string.experience_add))
				}
				if (state.experiences.size >= EXPERIENCES_LIMIT) {
					Text(
						stringResource(R.string.editor_experience_limit, EXPERIENCES_LIMIT),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}

				Text(stringResource(R.string.skills_title), style = MaterialTheme.typography.titleMedium)
				Text(
					stringResource(R.string.skills_hint),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				val add = {
					if (actions.addSkill(newSkill)) newSkill = ""
				}
				OutlinedTextField(
					value = newSkill,
					onValueChange = { newSkill = it },
					label = { Text(stringResource(R.string.skill_new)) },
					isError = state.skillError != null,
					enabled = !state.saving,
					supportingText = {
						Row(Modifier.fillMaxWidth()) {
							Text(state.skillError?.asString().orEmpty(), modifier = Modifier.weight(1f))
							Text("${state.form.skills.size}/$SKILLS_LIMIT")
						}
					},
					singleLine = true,
					trailingIcon = {
						IconButton(onClick = add) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.skill_add)) }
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
								Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.skill_remove, skill), Modifier.size(18.dp))
							},
						)
					}
				}
				if (state.skillSuggestions.isNotEmpty()) {
					Text(
						stringResource(R.string.editor_skill_suggestions),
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

				Text(stringResource(R.string.editor_languages), style = MaterialTheme.typography.titleMedium)
				state.languages.forEachIndexed { index, card ->
					key(card.key) {
						FocusTarget(focused = card.key == state.focusedCardKey, onFocused = actions::cardFocused) {
							LanguageCard(number = index + 1, card = card, enabled = !state.saving, actions = actions)
						}
					}
				}
				OutlinedButton(
					onClick = actions::addLanguage,
					enabled = state.canAddLanguage,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text(stringResource(R.string.editor_add_language))
				}
				if (state.languages.size >= LANGUAGES_LIMIT) {
					Text(
						stringResource(R.string.editor_language_limit, LANGUAGES_LIMIT),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}

				Text(stringResource(R.string.editor_courses), style = MaterialTheme.typography.titleMedium)
				Text(
					stringResource(R.string.editor_courses_hint),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				state.courses.forEachIndexed { index, card ->
					key(card.key) {
						FocusTarget(focused = card.key == state.focusedCardKey, onFocused = actions::cardFocused) {
							CourseCard(number = index + 1, card = card, enabled = !state.saving, actions = actions)
						}
					}
				}
				OutlinedButton(
					onClick = actions::addCourse,
					enabled = state.canAddCourse,
					modifier = Modifier.fillMaxWidth(),
				) {
					Icon(Icons.Rounded.Add, contentDescription = null)
					Spacer(Modifier.width(8.dp))
					Text(stringResource(R.string.editor_add_course))
				}
				if (state.courses.size >= COURSES_LIMIT) {
					Text(
						stringResource(R.string.editor_course_limit, COURSES_LIMIT),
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
						Text(stringResource(R.string.saving))
					} else {
						Text(stringResource(R.string.save))
					}
				}
				if (!state.canSave && !state.saving) {
					Text(
						stringResource(R.string.resume_save_hint),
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
			Text(stringResource(R.string.editor_no_experience), style = MaterialTheme.typography.bodyLarge)
		}
		hint?.let {
			Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
	}
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FocusTarget(focused: Boolean, onFocused: () -> Unit, content: @Composable () -> Unit) {
	val requester = remember { BringIntoViewRequester() }
	LaunchedEffect(focused) {
		if (focused) {
			withFrameNanos { }
			requester.bringIntoView()
			onFocused()
		}
	}
	Box(Modifier.bringIntoViewRequester(requester)) { content() }
}
