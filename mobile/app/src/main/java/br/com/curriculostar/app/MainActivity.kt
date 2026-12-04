package br.com.curriculostar.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.data.session.SessionState
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.login.LoginScreen
import br.com.curriculostar.app.ui.navigation.CurriculoStarNavHost
import br.com.curriculostar.app.ui.session.SessionViewModel
import br.com.curriculostar.app.ui.theme.CurriculoStarTheme

class MainActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge(
			statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
			navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
		)
		setContent {
			CurriculoStarTheme {
				Surface(modifier = Modifier.fillMaxSize()) {
					SessionAwareContent()
				}
			}
		}
	}
}

@Composable
private fun SessionAwareContent() {
	val sessionViewModel = appViewModel { SessionViewModel(it.sessionStore) }
	val state by sessionViewModel.state.collectAsStateWithLifecycle()
	when (val current = state) {
		SessionState.Checking -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
			CircularProgressIndicator()
		}
		is SessionState.LoggedOut -> LoginScreen(logoutReason = current.reason)
		is SessionState.LoggedIn -> CurriculoStarNavHost(onSignOut = sessionViewModel::signOut)
	}
}
