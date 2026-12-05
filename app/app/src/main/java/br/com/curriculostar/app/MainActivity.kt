package br.com.curriculostar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.curriculostar.app.ui.navigation.CurriculoStarNavHost
import br.com.curriculostar.app.ui.theme.CurriculoStarTheme

class MainActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			CurriculoStarTheme {
				CurriculoStarNavHost()
			}
		}
	}
}
