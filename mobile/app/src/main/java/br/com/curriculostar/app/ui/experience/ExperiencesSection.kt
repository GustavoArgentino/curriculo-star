package br.com.curriculostar.app.ui.experience

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.gap.countGaps
import br.com.curriculostar.app.ui.common.EmptyState
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.UiText
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString

@Composable
fun ExperiencesSection(
	resumeId: String?,
	onOpenExperience: (resumeId: String, experienceId: String?) -> Unit,
) {
	Text(stringResource(R.string.experiences_title), style = MaterialTheme.typography.titleMedium)
	if (resumeId == null) {
		Text(
			stringResource(R.string.experiences_save_first),
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
		return
	}

	val viewModel = appViewModel { ExperiencesViewModel(it.experienceRepository, resumeId) }
	val state by viewModel.state.collectAsStateWithLifecycle()
	val notice by viewModel.notice.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) { viewModel.load() }

	ExperiencesContent(
		state = state,
		notice = notice,
		onRetry = viewModel::load,
		onOpen = { experienceId -> onOpenExperience(resumeId, experienceId) },
		onDelete = viewModel::delete,
	)
}

@Composable
fun ExperiencesContent(
	state: UiState<List<Experience>>,
	notice: UiText?,
	onRetry: () -> Unit,
	onOpen: (experienceId: String?) -> Unit,
	onDelete: (experienceId: String) -> Unit,
) {
	var toDelete by remember { mutableStateOf<Experience?>(null) }

	Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
		when (state) {
			UiState.Loading -> Loading(stringResource(R.string.experiences_loading))
			is UiState.Error -> ErrorMessage(state.message.asString(), onRetry = onRetry)
			UiState.Empty -> EmptyState(
				icon = Icons.Outlined.WorkHistory,
				title = stringResource(R.string.experiences_empty_title),
				explanation = stringResource(R.string.experiences_empty_explanation),
			)
			is UiState.Success -> state.data.forEach { experience ->
				ExperienceCard(
					experience = experience,
					onEdit = { onOpen(experience.id) },
					onDelete = { toDelete = experience },
				)
			}
		}
		notice?.asString()?.let {
			Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
		}
		OutlinedButton(onClick = { onOpen(null) }, modifier = Modifier.fillMaxWidth()) {
			Icon(Icons.Rounded.Add, contentDescription = null)
			Text(stringResource(R.string.experience_add), modifier = Modifier.padding(start = 8.dp))
		}
	}

	toDelete?.let { experience ->
		AlertDialog(
			onDismissRequest = { toDelete = null },
			icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
			title = { Text(stringResource(R.string.experience_delete_title)) },
			text = { Text(stringResource(R.string.experience_delete_message, experience.data.organization)) },
			confirmButton = {
				TextButton(onClick = {
					onDelete(experience.id)
					toDelete = null
				}) { Text(stringResource(R.string.delete)) }
			},
			dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) } },
		)
	}
}

@Composable
private fun ExperienceCard(experience: Experience, onEdit: () -> Unit, onDelete: () -> Unit) {
	var menuOpen by remember { mutableStateOf(false) }
	val data = experience.data
	Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit)) {
		Row(
			modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Column(Modifier.weight(1f)) {
				Text(
					listOfNotNull(data.role, data.organization).joinToString(" · "),
					style = MaterialTheme.typography.titleSmall,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
				)
				Text(
					"${stringResource(data.type.labelRes)} · ${describePeriod(data.startDate, data.endDate)}",
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
				val gaps = countGaps(data)
				if (gaps > 0) {
					Text(
						if (gaps == 1) "1 lacuna para completar" else "$gaps lacunas para completar",
						style = MaterialTheme.typography.labelMedium,
						color = MaterialTheme.colorScheme.error,
					)
				}
			}
			Box {
				IconButton(onClick = { menuOpen = true }) {
					Icon(
						Icons.Outlined.MoreVert,
						contentDescription = stringResource(R.string.experience_options, data.organization),
					)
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
