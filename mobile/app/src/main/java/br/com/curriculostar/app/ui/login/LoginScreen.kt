package br.com.curriculostar.app.ui.login

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.session.LogoutReason
import br.com.curriculostar.app.data.status.dto.ServerStatus
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString
import br.com.curriculostar.app.ui.theme.DarkUpplyPurple
import br.com.curriculostar.app.ui.theme.UpplyPurple
import br.com.curriculostar.app.ui.theme.White

@Composable
fun LoginScreen(logoutReason: LogoutReason?) {
	val loginViewModel = appViewModel { LoginViewModel(it.authRepository, it.googleSignIn) }
	val statusViewModel = appViewModel { ServerStatusViewModel(it.statusRepository) }
	val loginState by loginViewModel.state.collectAsStateWithLifecycle()
	val serverState by statusViewModel.state.collectAsStateWithLifecycle()
	val context = LocalContext.current

	LoginContent(
		loginState = loginState,
		serverState = serverState,
		logoutReason = logoutReason,
		onSignIn = { loginViewModel.signIn(context) },
		onRetryServer = statusViewModel::load,
	)
}

@Composable
fun LoginContent(
	loginState: LoginUiState,
	serverState: UiState<ServerStatus>,
	logoutReason: LogoutReason?,
	onSignIn: () -> Unit,
	onRetryServer: () -> Unit,
) {
	LightStatusBar()

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Brush.verticalGradient(listOf(DarkUpplyPurple, UpplyPurple))),
	) {
		Column(
			modifier = Modifier.fillMaxSize(),
			horizontalAlignment = Alignment.CenterHorizontally,
		) {
			Column(
				modifier = Modifier
					.weight(1f)
					.fillMaxWidth()
					.statusBarsPadding()
					.padding(horizontal = 32.dp),
				horizontalAlignment = Alignment.CenterHorizontally,
				verticalArrangement = Arrangement.Center,
			) {
				Image(
					painter = painterResource(R.drawable.logo_upply_white),
					contentDescription = stringResource(R.string.app_name),
					modifier = Modifier.fillMaxWidth(0.72f),
				)
				Spacer(Modifier.height(20.dp))
				Text(
					stringResource(R.string.login_tagline),
					style = MaterialTheme.typography.titleMedium,
					color = White.copy(alpha = 0.88f),
					textAlign = TextAlign.Center,
				)
			}
			InputPanel(
				loginState = loginState,
				serverState = serverState,
				logoutReason = logoutReason,
				onSignIn = onSignIn,
				onRetry = onRetryServer,
			)
		}
	}
}

@Composable
private fun InputPanel(
	loginState: LoginUiState,
	serverState: UiState<*>,
	logoutReason: LogoutReason?,
	onSignIn: () -> Unit,
	onRetry: () -> Unit,
) {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
		color = Color.Black.copy(alpha = 0.32f),
		contentColor = White,
	) {
		Column(
			modifier = Modifier
				.navigationBarsPadding()
				.padding(horizontal = 24.dp, vertical = 28.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			if (serverState is UiState.Error) {
				ServerNotice(serverState.message.asString(), onRetry)
			}
			val signingIn = loginState == LoginUiState.SigningIn
			Button(
				onClick = onSignIn,
				enabled = !signingIn && serverState is UiState.Success,
				modifier = Modifier.fillMaxWidth().height(56.dp),
				shape = RoundedCornerShape(28.dp),
				colors = ButtonDefaults.buttonColors(
					containerColor = White,
					contentColor = DarkUpplyPurple,
					disabledContainerColor = White.copy(alpha = 0.55f),
					disabledContentColor = DarkUpplyPurple.copy(alpha = 0.7f),
				),
			) {
				if (signingIn) {
					CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = UpplyPurple)
					Spacer(Modifier.size(12.dp))
					Text(stringResource(R.string.login_signing_in), style = MaterialTheme.typography.titleSmall)
				} else {
					Image(painter = painterResource(R.drawable.ic_google), contentDescription = null)
					Spacer(Modifier.size(12.dp))
					Text(stringResource(R.string.login_sign_in), style = MaterialTheme.typography.titleSmall)
				}
			}
			val message = (loginState as? LoginUiState.Error)?.message?.asString()
				?: logoutReason?.let { stringResource(it.messageId()) }
			message?.let { PanelMessage(it) }
		}
	}
}

@Composable
private fun PanelMessage(text: String) {
	Surface(
		shape = RoundedCornerShape(16.dp),
		color = MaterialTheme.colorScheme.errorContainer,
		contentColor = MaterialTheme.colorScheme.onErrorContainer,
		modifier = Modifier.fillMaxWidth(),
	) {
		Row(
			modifier = Modifier.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(12.dp),
		) {
			Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
			Text(text, style = MaterialTheme.typography.bodyMedium)
		}
	}
}

@Composable
private fun ServerNotice(message: String, onRetry: () -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = White)
		Spacer(Modifier.height(8.dp))
		Text(message, textAlign = TextAlign.Center, color = White)
		TextButton(
			onClick = onRetry,
			colors = ButtonDefaults.textButtonColors(contentColor = White),
		) {
			Text(stringResource(R.string.retry))
		}
	}
}

@Composable
private fun LightStatusBar() {
	val view = LocalView.current
	if (view.isInEditMode) return
	DisposableEffect(view) {
		val window = (view.context as? Activity)?.window
		val controller = window?.let { WindowCompat.getInsetsController(it, view) }
		val lightStatusBefore = controller?.isAppearanceLightStatusBars ?: true
		val lightNavigationBefore = controller?.isAppearanceLightNavigationBars ?: true
		controller?.isAppearanceLightStatusBars = false
		controller?.isAppearanceLightNavigationBars = false
		onDispose {
			controller?.isAppearanceLightStatusBars = lightStatusBefore
			controller?.isAppearanceLightNavigationBars = lightNavigationBefore
		}
	}
}

private fun LogoutReason.messageId(): Int = when (this) {
	LogoutReason.Expired -> R.string.session_expired
}
