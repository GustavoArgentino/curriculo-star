package br.com.curriculostar.app.ui.resumes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.profile.dto.Profile
import br.com.curriculostar.app.ui.common.EmptyState
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString

@Composable
fun MyResumesScreen(onSignOut: () -> Unit) {
	val viewModel = appViewModel { MyProfileViewModel(it.profileRepository) }
	val state by viewModel.state.collectAsStateWithLifecycle()

	MyResumesContent(state, onRetry = viewModel::load, onSignOut = onSignOut)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResumesContent(state: UiState<Profile>, onRetry: () -> Unit, onSignOut: () -> Unit) {
	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.resumes_title)) },
				actions = { AccountMenu(onSignOut = onSignOut) },
			)
		},
	) { spacing ->
		Column(
			modifier = Modifier.fillMaxSize().padding(spacing).padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			when (state) {
				UiState.Loading -> Loading(stringResource(R.string.profile_loading))
				is UiState.Error -> ErrorMessage(state.message.asString(), onRetry = onRetry)
				is UiState.Success -> Greeting(state.data)
			}
			EmptyState(
				icon = Icons.Outlined.Description,
				title = stringResource(R.string.resumes_empty_title),
				explanation = stringResource(R.string.resumes_empty_explanation),
			)
		}
	}
}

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
