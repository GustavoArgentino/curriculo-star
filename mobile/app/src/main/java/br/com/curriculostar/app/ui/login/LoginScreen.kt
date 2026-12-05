package br.com.curriculostar.app.ui.login

import android.content.Context
import android.util.Log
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.curriculostar.app.ui.common.UiState
import br.com.curriculostar.app.ui.common.appContainer
import br.com.curriculostar.app.ui.common.asString
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@Composable
fun LoginScreen() {
	val container = appContainer()
	val loginViewModel: LoginViewModel = viewModel(
		factory = viewModelFactory { initializer { LoginViewModel(container.authRepository) } },
	)
	val statusViewModel: ServerStatusViewModel = viewModel(
		factory = viewModelFactory { initializer { ServerStatusViewModel(container.statusRepository) } },
	)
	val loginState by loginViewModel.state.collectAsStateWithLifecycle()
	val serverState by statusViewModel.state.collectAsStateWithLifecycle()
	val context = LocalContext.current
	val scope = rememberCoroutineScope()

	val signIn: () -> Unit = {
		loginViewModel.startedAccountChoice()
		scope.launch {
			when (val result = getGoogleIdToken(context, container.googleWebClientId)) {
				is GoogleResult.Token -> loginViewModel.signInWithToken(result.idToken)
				GoogleResult.Cancelled -> loginViewModel.googleCancelled()
				is GoogleResult.Failure -> loginViewModel.googleFailed(result.message)
			}
		}
	}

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
		Text("Currículo Star", style = MaterialTheme.typography.headlineMedium)
		Spacer(Modifier.height(8.dp))
		Text(
			"Monte seu currículo no formato STAR e descubra o quanto ele combina com cada vaga.",
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			textAlign = TextAlign.Center,
		)
		Spacer(Modifier.height(32.dp))

		when (val server = serverState) {
			is UiState.Error -> ServerNotice(server.message.asString(), onRetry = statusViewModel::load)
			else -> Unit
		}

		val signingIn = loginState == LoginUiState.SigningIn
		Button(
			onClick = signIn,
			enabled = !signingIn && serverState is UiState.Success,
			modifier = Modifier.fillMaxWidth().height(52.dp),
		) {
			if (signingIn) {
				CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
				Spacer(Modifier.size(12.dp))
				Text("Entrando…")
			} else {
				Text("Entrar com Google")
			}
		}

		(loginState as? LoginUiState.Error)?.let { error ->
			Spacer(Modifier.height(16.dp))
			Card(
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
				modifier = Modifier.fillMaxWidth(),
			) {
				Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
					Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
					Spacer(Modifier.height(8.dp))
					Text(error.message.asString(), textAlign = TextAlign.Center)
				}
			}
		}
	}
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
		TextButton(onClick = onRetry) { Text("Tentar de novo") }
	}
}

private sealed interface GoogleResult {
	data class Token(val idToken: String) : GoogleResult
	data object Cancelled : GoogleResult
	data class Failure(val message: String) : GoogleResult
}

private suspend fun getGoogleIdToken(context: Context, webClientId: String): GoogleResult {
	if (webClientId.isBlank()) {
		return GoogleResult.Failure("O login com Google ainda não foi configurado neste app.")
	}
	val request = GetCredentialRequest.Builder()
		.addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
		.build()
	return try {
		val credential = CredentialManager.create(context).getCredential(context, request).credential
		if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
			GoogleResult.Token(GoogleIdTokenCredential.createFrom(credential.data).idToken)
		} else {
			GoogleResult.Failure("O Google respondeu de um jeito inesperado. Tente de novo.")
		}
	} catch (e: GetCredentialCancellationException) {
		GoogleResult.Cancelled
	} catch (e: NoCredentialException) {
		Log.w("LoginGoogle", "No Google credential available", e)
		GoogleResult.Failure("Nenhuma conta Google foi encontrada neste aparelho.")
	} catch (e: GetCredentialException) {
		Log.w("LoginGoogle", "Failed to get the Google credential: ${e.type}", e)
		GoogleResult.Failure("Não foi possível falar com o Google. Tente de novo.")
	}
}
