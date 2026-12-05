package br.com.curriculostar.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.curriculostar.app.AppContainer
import br.com.curriculostar.app.CurriculoStarApp

@Composable
fun appContainer(): AppContainer =
	(LocalContext.current.applicationContext as CurriculoStarApp).container

@Composable
inline fun <reified VM : ViewModel> appViewModel(crossinline create: (AppContainer) -> VM): VM {
	val container = appContainer()
	return viewModel(factory = viewModelFactory { initializer { create(container) } })
}
