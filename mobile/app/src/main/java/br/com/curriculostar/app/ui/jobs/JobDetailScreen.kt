package br.com.curriculostar.app.ui.jobs

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.job.dto.JobPosting
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(jobId: String, onBack: () -> Unit) {
	val viewModel = appViewModel { JobDetailViewModel(it.jobRepository, jobId) }
	val compatibility = appViewModel {
		CompatibilityViewModel(it.analysisRepository, it.resumeRepository, it.preferencesStore, jobId)
	}
	val compatibilityState by compatibility.state.collectAsStateWithLifecycle()
	val state by viewModel.state.collectAsStateWithLifecycle()
	val saving by viewModel.saving.collectAsStateWithLifecycle()
	val notice by viewModel.notice.collectAsStateWithLifecycle()
	val noticeText = notice?.asString()
	val snackbar = remember { SnackbarHostState() }

	LaunchedEffect(noticeText) {
		noticeText?.let {
			snackbar.showSnackbar(it)
			viewModel.noticeShown()
		}
	}

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.job_detail_title)) },
				navigationIcon = {
					IconButton(onClick = onBack) {
						Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
					}
				},
				actions = {
					(state as? UiState.Success)?.data?.let { job ->
						IconButton(onClick = viewModel::toggleSaved, enabled = !saving) {
							Icon(
								if (job.saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
								contentDescription = if (job.saved) stringResource(R.string.job_unsave) else stringResource(R.string.job_save),
							)
						}
					}
				},
			)
		},
		snackbarHost = { SnackbarHost(snackbar) },
	) { spacing ->
		val modifier = Modifier.padding(spacing)
		when (val current = state) {
			UiState.Loading, UiState.Empty -> Loading(stringResource(R.string.job_loading), modifier)
			is UiState.Error -> ErrorMessage(current.message.asString(), onRetry = viewModel::load, modifier = modifier)
			is UiState.Success -> Detail(current.data, modifier) {
				CompatibilityCard(
					state = compatibilityState,
					onCalculate = compatibility::calculate,
					onRetry = compatibility::retry,
				)
			}
		}
	}
}

@Composable
private fun Detail(job: JobPosting, modifier: Modifier, compatibility: @Composable () -> Unit) {
	val context = LocalContext.current
	Column(
		modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Text(job.title, style = MaterialTheme.typography.headlineSmall)
		job.companyAndCity()?.let {
			Text(it, style = MaterialTheme.typography.titleSmall)
		}
		job.formattedSalary()?.let {
			Text(it, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
		}
		compatibility()
		Text(stringResource(R.string.job_description_title), style = MaterialTheme.typography.titleMedium)
		JobDescription(job.description)
		Button(
			onClick = {
				try {
					context.startActivity(Intent(Intent.ACTION_VIEW, job.url.toUri()))
				} catch (e: ActivityNotFoundException) {
					Toast.makeText(context, context.getString(R.string.job_no_browser), Toast.LENGTH_SHORT).show()
				}
			},
			modifier = Modifier.fillMaxWidth(),
		) {
			Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
			Text(stringResource(R.string.job_open_full), modifier = Modifier.padding(start = 8.dp))
		}
	}
}
