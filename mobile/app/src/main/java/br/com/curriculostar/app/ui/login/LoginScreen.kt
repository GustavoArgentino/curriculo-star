package br.com.curriculostar.app.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.curriculostar.app.R
import br.com.curriculostar.app.data.session.LogoutReason
import br.com.curriculostar.app.data.status.dto.ServerStatus
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.appViewModel
import br.com.curriculostar.app.ui.common.asString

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
	Column(
		modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center,
	) {
		Icon(
			Icons.Rounded.Star,
			contentDescription = null,
			tint = MaterialTheme.colorScheme.secondary,
			modifier = Modifier.size(72.dp),
		)
		Spacer(Modifier.height(16.dp))
		Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
		Spacer(Modifier.height(8.dp))
		Text(
			stringResource(R.string.login_tagline),
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
		)
		Spacer(Modifier.height(32.dp))

		if (serverState is UiState.Error) {
			ServerNotice(serverState.message.asString(), onRetry = onRetryServer)
		}

		val signingIn = loginState == LoginUiState.SigningIn
		Button(
			onClick = onSignIn,
			enabled = !signingIn && serverState is UiState.Success,
			modifier = Modifier.fillMaxWidth().height(52.dp),
		) {
			if (signingIn) {
				CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
				Spacer(Modifier.size(12.dp))
				Text(stringResource(R.string.login_signing_in))
			} else {
				Text(stringResource(R.string.login_sign_in))
			}
		}

		val message = (loginState as? LoginUiState.Error)?.message?.asString()
			?: logoutReason?.let { stringResource(it.messageId()) }
		message?.let { text ->
			Spacer(Modifier.height(16.dp))
			Card(
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
				modifier = Modifier.fillMaxWidth(),
			) {
				Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
					Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
					Spacer(Modifier.height(8.dp))
					Text(text, textAlign = TextAlign.Center)
				}
			}
		}
	}
}

private fun LogoutReason.messageId(): Int = when (this) {
	LogoutReason.Expired -> R.string.session_expired
}

@Composable
private fun ServerNotice(message: String, onRetry: () -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
		Spacer(Modifier.height(8.dp))
		Text(message, textAlign = TextAlign.Center)
		TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
	}
}
