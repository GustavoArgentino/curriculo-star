package br.com.curriculostar.app.ui.resumes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.curriculostar.app.appContainer
import br.com.curriculostar.app.data.status.ServerStatus
import br.com.curriculostar.app.ui.common.EmptyState
import br.com.curriculostar.app.ui.common.ErrorMessage
import br.com.curriculostar.app.ui.common.Loading
import br.com.curriculostar.app.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResumesScreen() {
	val container = appContainer()
	val viewModel: ServerStatusViewModel = viewModel(
		factory = viewModelFactory { initializer { ServerStatusViewModel(container.statusRepository) } },
	)
	val state by viewModel.state.collectAsStateWithLifecycle()

	Scaffold(topBar = { TopAppBar(title = { Text("Meus currículos") }) }) { spacing ->
		Column(
			modifier = Modifier.fillMaxSize().padding(spacing).padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			when (val current = state) {
				UiState.Loading -> Loading("Conectando ao servidor…")
				is UiState.Error -> ErrorMessage(current.message, onRetry = viewModel::load)
				is UiState.Success -> ServerConnected(current.data)
				UiState.Empty -> Unit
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
private fun ServerConnected(status: ServerStatus) {
	Card(
		modifier = Modifier.fillMaxWidth(),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
	) {
		Row(
			modifier = Modifier.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(12.dp),
		) {
			Icon(Icons.Outlined.CheckCircle, contentDescription = null)
			Column {
				Text("Conectado", style = MaterialTheme.typography.titleMedium)
				Text(
					"Servidor: ${status.server} · Banco: ${status.database}",
					style = MaterialTheme.typography.bodyMedium,
				)
			}
		}
	}
}
