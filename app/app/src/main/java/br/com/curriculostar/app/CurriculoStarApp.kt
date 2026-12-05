package br.com.curriculostar.app

import android.app.Application

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

class CurriculoStarApp : Application() {
	lateinit var container: AppContainer
		private set

	override fun onCreate() {
		super.onCreate()
		container = AppContainer()
	}
}

@Composable
fun appContainer(): AppContainer =
	(LocalContext.current.applicationContext as CurriculoStarApp).container
