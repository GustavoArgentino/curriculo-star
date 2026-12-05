package br.com.curriculostar.app.ui.jobs

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.curriculostar.app.ui.common.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen() {
	Scaffold(topBar = { TopAppBar(title = { Text("Vagas") }) }) { spacing ->
		EmptyState(
			icon = Icons.Outlined.Work,
			title = "As vagas vão aparecer aqui",
			explanation = "Em breve você poderá buscar vagas e ver a compatibilidade com o seu currículo.",
			modifier = Modifier.fillMaxSize().padding(spacing),
		)
	}
}
