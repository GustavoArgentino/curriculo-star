package br.com.curriculostar.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import br.com.curriculostar.app.AppContainer
import br.com.curriculostar.app.CurriculoStarApp

@Composable
fun appContainer(): AppContainer =
	(LocalContext.current.applicationContext as CurriculoStarApp).container
