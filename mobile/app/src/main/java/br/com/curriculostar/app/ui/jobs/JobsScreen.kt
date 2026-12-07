package br.com.curriculostar.app.ui.jobs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.ui.common.EmptyState
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(onOpenJob: (String) -> Unit) {
	val viewModel = appViewModel {
		JobsViewModel(it.resumeRepository, it.jobRepository, it.preferencesStore, it.analysisRepository)
	}
	val state by viewModel.state.collectAsStateWithLifecycle()

	LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.updateScores() }

	Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.jobs_title)) }) }) { spacing ->
		Column(modifier = Modifier.fillMaxSize().padding(spacing)) {
			SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
				JobFilter.entries.forEachIndexed { index, filter ->
					SegmentedButton(
						selected = state.filter == filter,
						onClick = { viewModel.show(filter) },
						shape = SegmentedButtonDefaults.itemShape(index, JobFilter.entries.size),
					) {
						Text(filter.label)
					}
				}
			}
			when (state.filter) {
				JobFilter.Search -> Search(state, viewModel, onOpenJob)
				JobFilter.Saved -> Saved(state.saved, state.scores, viewModel::loadSaved, onOpenJob)
			}
		}
	}
}

@Composable
private fun Search(state: JobsUiState, viewModel: JobsViewModel, onOpenJob: (String) -> Unit) {
	Column(
		modifier = Modifier.padding(horizontal = 16.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		if (state.resumes.isNotEmpty()) {
			ResumeSelector(state, viewModel::selectResume)
		}
		OutlinedTextField(
			value = state.keyword,
			onValueChange = viewModel::changeKeyword,
			label = { Text(stringResource(R.string.jobs_keyword)) },
			singleLine = true,
			modifier = Modifier.fillMaxWidth(),
			keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
			keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
		)
		Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			OutlinedTextField(
				value = state.city,
				onValueChange = viewModel::changeCity,
				label = { Text(stringResource(R.string.jobs_city)) },
				singleLine = true,
				modifier = Modifier.weight(1f),
				keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
				keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
			)
			FilledTonalButton(onClick = viewModel::search, enabled = state.search != SearchUiState.Searching) {
				Icon(Icons.Rounded.Search, contentDescription = null)
				Text(stringResource(R.string.jobs_search), modifier = Modifier.padding(start = 4.dp))
			}
		}
	}
	when (val search = state.search) {
		SearchUiState.Idle -> EmptyState(
			icon = Icons.Outlined.Work,
			title = stringResource(R.string.jobs_idle_title),
			explanation = stringResource(R.string.jobs_idle_text),
			modifier = Modifier.fillMaxSize(),
		)
		SearchUiState.Searching -> Loading(stringResource(R.string.jobs_searching), Modifier.fillMaxSize())
		SearchUiState.Empty -> EmptyState(
			icon = Icons.Outlined.SearchOff,
			title = stringResource(R.string.jobs_empty_title),
			explanation = stringResource(R.string.jobs_empty_text),
			modifier = Modifier.fillMaxSize(),
		)
		is SearchUiState.Error -> ErrorMessage(search.message.asString(), onRetry = viewModel::search, modifier = Modifier.fillMaxSize())
		is SearchUiState.Result -> JobList(search, state.scores, onOpenJob)
	}
}

@Composable
private fun Saved(
	saved: SearchUiState,
	scores: Map<String, Int>,
	onRetry: () -> Unit,
	onOpenJob: (String) -> Unit,
) {
	when (saved) {
		SearchUiState.Idle, SearchUiState.Searching -> Loading(stringResource(R.string.jobs_saved_loading), Modifier.fillMaxSize())
		SearchUiState.Empty -> EmptyState(
			icon = Icons.Outlined.BookmarkBorder,
			title = stringResource(R.string.jobs_saved_empty_title),
			explanation = stringResource(R.string.jobs_saved_empty_text),
			modifier = Modifier.fillMaxSize(),
		)
		is SearchUiState.Error -> ErrorMessage(saved.message.asString(), onRetry = onRetry, modifier = Modifier.fillMaxSize())
		is SearchUiState.Result -> JobList(saved, scores, onOpenJob)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumeSelector(state: JobsUiState, onSelect: (String) -> Unit) {
	var open by remember { mutableStateOf(false) }
	val selected = state.resumes.firstOrNull { it.id == state.selectedResume }
	ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
		OutlinedTextField(
			value = selected?.title.orEmpty(),
			onValueChange = {},
			readOnly = true,
			label = { Text(stringResource(R.string.jobs_resume)) },
			trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open) },
			modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
		)
		ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
			state.resumes.forEach { resume ->
				DropdownMenuItem(
					text = { Text(resume.title) },
					onClick = {
						open = false
						onSelect(resume.id)
					},
				)
			}
		}
	}
}

@Composable
private fun JobList(search: SearchUiState.Result, scores: Map<String, Int>, onOpenJob: (String) -> Unit) {
	LazyColumn(
		contentPadding = PaddingValues(16.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		if (search.outdated) {
			item {
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
					Icon(
						Icons.Outlined.CloudOff,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.error,
						modifier = Modifier.size(18.dp),
					)
					Text(
						stringResource(R.string.jobs_stale),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.error,
					)
				}
			}
		}
		items(search.jobs, key = { it.id }) { job -> JobCard(job, scores[job.id]) { onOpenJob(job.id) } }
	}
}

@Composable
private fun JobCard(job: JobPosting, score: Int?, onOpen: () -> Unit) {
	Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
		Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
			Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
				Text(job.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
				if (job.saved) {
					Icon(
						Icons.Rounded.Bookmark,
						contentDescription = stringResource(R.string.jobs_saved_icon),
						tint = MaterialTheme.colorScheme.primary,
						modifier = Modifier.size(20.dp),
					)
				}
			}
			job.companyAndCity()?.let {
				Text(
					it,
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}
			job.formattedSalary()?.let {
				Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
			}
			score?.let {
				Text(
					stringResource(R.string.jobs_compatibility, it),
					style = MaterialTheme.typography.labelLarge,
					color = scoreColor(it),
				)
			}
		}
	}
}
