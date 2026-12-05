package br.com.curriculostar.app

import android.app.Application

class CurriculoStarApp : Application() {
	lateinit var container: AppContainer
		private set

	override fun onCreate() {
		super.onCreate()
		container = AppContainer(this)
	}
}
