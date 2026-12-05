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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.curriculostar.app.data.profile.dto.Profile
import br.com.curriculostar.app.ui.common.EmptyState
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.appContainer
import br.com.curriculostar.app.ui.common.asString
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResumesScreen() {
	val container = appContainer()
	val viewModel: MyProfileViewModel = viewModel(
		factory = viewModelFactory { initializer { MyProfileViewModel(container.profileRepository) } },
	)
	val state by viewModel.state.collectAsStateWithLifecycle()
	val scope = rememberCoroutineScope()

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text("Meus currículos") },
				actions = { AccountMenu(onSignOut = { scope.launch { container.sessionStore.clear() } }) },
			)
		},
	) { spacing ->
		Column(
			modifier = Modifier.fillMaxSize().padding(spacing).padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			when (val current = state) {
				UiState.Loading -> Loading("Carregando seu perfil…")
				is UiState.Error -> ErrorMessage(current.message.asString(), onRetry = viewModel::load)
				is UiState.Success -> Greeting(current.data)
			}
			EmptyState(
				icon = Icons.Outlined.Description,
				title = "Seus currículos vão aparecer aqui",
				explanation = "Em breve você poderá criar e editar currículos no formato STAR.",
			)
		}
	}
}

@Composable
private fun AccountMenu(onSignOut: () -> Unit) {
	var open by remember { mutableStateOf(false) }
	Box {
		IconButton(onClick = { open = true }) {
			Icon(Icons.Outlined.MoreVert, contentDescription = "Mais opções")
		}
		DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
			DropdownMenuItem(
				text = { Text("Sair") },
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
			Text("Olá, ${profile.name.substringBefore(' ')}!", style = MaterialTheme.typography.titleLarge)
			Text(profile.email, style = MaterialTheme.typography.bodyMedium)
		}
	}
}
