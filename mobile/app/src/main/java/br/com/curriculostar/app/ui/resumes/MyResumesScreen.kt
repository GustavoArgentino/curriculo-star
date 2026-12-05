package br.com.curriculostar.app.ui.resumes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.profile.dto.Profile
import br.com.curriculostar.app.data.resume.dto.ResumeSummary
import br.com.curriculostar.app.ui.common.EmptyState
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString
import br.com.curriculostar.app.ui.pdf.GeneratePdfViewModel
import br.com.curriculostar.app.ui.pdf.PdfControls
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun MyResumesScreen(
	onSignOut: () -> Unit,
	onCreate: () -> Unit,
	onEdit: (String) -> Unit,
	onOpenExperience: (resumeId: String, experienceId: String) -> Unit,
) {
	val profileViewModel = appViewModel { MyProfileViewModel(it.profileRepository) }
	val resumesViewModel = appViewModel { ResumesViewModel(it.resumeRepository) }
	val pdf = appViewModel { GeneratePdfViewModel(it.resumeRepository, it.experienceRepository, it.pdfRepository) }
	PdfControls(pdf, onOpenGap = { id, gap ->
		gap.experienceId?.let { onOpenExperience(id, it) } ?: onEdit(id)
	})
	val profile by profileViewModel.state.collectAsStateWithLifecycle()
	val resumes by resumesViewModel.state.collectAsStateWithLifecycle()
	val notice by resumesViewModel.notice.collectAsStateWithLifecycle()
	val duplicating by resumesViewModel.duplicating.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) { resumesViewModel.load() }

	MyResumesContent(
		profile = profile,
		resumes = resumes,
		notice = notice,
		duplicating = duplicating,
		onRetryProfile = profileViewModel::load,
		onRetryResumes = resumesViewModel::load,
		onDelete = resumesViewModel::delete,
		onDuplicate = resumesViewModel::duplicate,
		onGeneratePdf = pdf::generate,
		onNoticeShown = resumesViewModel::noticeShown,
		onSignOut = onSignOut,
		onCreate = onCreate,
		onEdit = onEdit,
	)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResumesContent(
	profile: UiState<Profile>,
	resumes: UiState<List<ResumeSummary>>,
	notice: UiText?,
	duplicating: String?,
	onRetryProfile: () -> Unit,
	onRetryResumes: () -> Unit,
	onDelete: (String) -> Unit,
	onDuplicate: (String) -> Unit,
	onGeneratePdf: (String) -> Unit,
	onNoticeShown: () -> Unit,
	onSignOut: () -> Unit,
	onCreate: () -> Unit,
	onEdit: (String) -> Unit,
) {
	val noticeText = notice?.asString()
	val snackbar = remember { SnackbarHostState() }
	var toDelete by remember { mutableStateOf<ResumeSummary?>(null) }

	LaunchedEffect(noticeText) {
		noticeText?.let {
			snackbar.showSnackbar(it)
			onNoticeShown()
		}
	}

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.resumes_title)) },
				actions = { AccountMenu(onSignOut = onSignOut) },
			)
		},
		floatingActionButton = {
			ExtendedFloatingActionButton(
				onClick = onCreate,
				icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
				text = { Text(stringResource(R.string.resume_new)) },
			)
		},
		snackbarHost = { SnackbarHost(snackbar) },
	) { spacing ->
		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(spacing),
			contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			item {
				when (profile) {
					is UiState.Success -> Greeting(profile.data)
					is UiState.Error -> ErrorMessage(profile.message.asString(), onRetry = onRetryProfile)
					else -> Unit
				}
			}
			when (resumes) {
				UiState.Loading -> item { Loading(stringResource(R.string.resumes_loading)) }
				is UiState.Error -> item {
					ErrorMessage(resumes.message.asString(), onRetry = onRetryResumes)
				}
				UiState.Empty -> item {
					EmptyState(
						icon = Icons.Outlined.Description,
						title = stringResource(R.string.resumes_empty_title),
						explanation = stringResource(R.string.resumes_empty_explanation),
					)
				}
				is UiState.Success -> items(resumes.data, key = { it.id }) { resume ->
					ResumeCard(
						resume = resume,
						duplicatingThis = duplicating == resume.id,
						onEdit = { onEdit(resume.id) },
						onDuplicate = { onDuplicate(resume.id) },
						onGeneratePdf = { onGeneratePdf(resume.id) },
						onDelete = { toDelete = resume },
					)
				}
			}
		}
	}

	toDelete?.let { resume ->
		AlertDialog(
			onDismissRequest = { toDelete = null },
			icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
			title = { Text(stringResource(R.string.resume_delete_title)) },
			text = { Text(stringResource(R.string.resume_delete_message, resume.title)) },
			confirmButton = {
				TextButton(onClick = {
					onDelete(resume.id)
					toDelete = null
				}) { Text(stringResource(R.string.delete)) }
			},
			dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) } },
		)
	}
}

@Composable
private fun ResumeCard(
	resume: ResumeSummary,
	duplicatingThis: Boolean,
	onEdit: () -> Unit,
	onDuplicate: () -> Unit,
	onGeneratePdf: () -> Unit,
	onDelete: () -> Unit,
) {
	var menuOpen by remember { mutableStateOf(false) }
	Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit)) {
		Row(
			modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Icon(Icons.Outlined.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
			Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
				Text(
					resume.title,
					style = MaterialTheme.typography.titleMedium,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
				Text(
					if (duplicatingThis) stringResource(R.string.resume_duplicating) else stringResource(R.string.resume_updated_at, formatDate(resume.updatedAt)),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}
			Box {
				if (duplicatingThis) {
					CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
				} else {
					IconButton(onClick = { menuOpen = true }) {
						Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.resume_options, resume.title))
					}
				}
				DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
					DropdownMenuItem(
						text = { Text(stringResource(R.string.edit)) },
						leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
						onClick = {
							menuOpen = false
							onEdit()
						},
					)
					DropdownMenuItem(
						text = { Text(stringResource(R.string.resume_generate_pdf)) },
						leadingIcon = { Icon(Icons.Outlined.PictureAsPdf, contentDescription = null) },
						onClick = {
							menuOpen = false
							onGeneratePdf()
						},
					)
					DropdownMenuItem(
						text = { Text(stringResource(R.string.duplicate)) },
						leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
						onClick = {
							menuOpen = false
							onDuplicate()
						},
					)
					DropdownMenuItem(
						text = { Text(stringResource(R.string.delete)) },
						leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
						onClick = {
							menuOpen = false
							onDelete()
						},
					)
				}
			}
		}
	}
}

private fun formatDate(instant: String): String =
	runCatching { Instant.parse(instant).atZone(ZoneId.systemDefault()).format(DATE_FORMAT) }.getOrDefault("")

@Composable
private fun AccountMenu(onSignOut: () -> Unit) {
	var open by remember { mutableStateOf(false) }
	Box {
		IconButton(onClick = { open = true }) {
			Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.more_options))
		}
		DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
			DropdownMenuItem(
				text = { Text(stringResource(R.string.sign_out)) },
				leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null) },
				onClick = {
					open = false
					onSignOut()
				},
			)
		}
	}
}

@Composable
private fun Greeting(profile: Profile) {
	Card(
		modifier = Modifier.fillMaxWidth(),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
	) {
		Column(Modifier.padding(16.dp)) {
			Text(stringResource(R.string.profile_greeting, profile.name.substringBefore(' ')), style = MaterialTheme.typography.titleLarge)
			Text(profile.email, style = MaterialTheme.typography.bodyMedium)
		}
	}
}
