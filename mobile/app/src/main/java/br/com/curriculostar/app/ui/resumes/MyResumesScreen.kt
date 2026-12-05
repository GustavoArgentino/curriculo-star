package br.com.curriculostar.app.ui.resumes

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.curriculostar.app.ui.common.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResumesScreen() {
	Scaffold(topBar = { TopAppBar(title = { Text("Meus currículos") }) }) { spacing ->
		EmptyState(
			icon = Icons.Outlined.Description,
			title = "Seus currículos vão aparecer aqui",
			explanation = "Em breve você poderá criar e editar currículos no formato STAR.",
			modifier = Modifier.fillMaxSize().padding(spacing),
		)
	}
}
