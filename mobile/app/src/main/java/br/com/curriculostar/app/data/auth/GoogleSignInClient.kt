package br.com.curriculostar.app.data.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import br.com.curriculostar.app.data.auth.dto.GoogleSignInResult
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class GoogleSignInClient(private val webClientId: String) : GoogleSignIn {

	override suspend fun idToken(context: Context): GoogleSignInResult {
		if (webClientId.isBlank()) {
			return GoogleSignInResult.NotConfigured
		}
		val request = GetCredentialRequest.Builder()
			.addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
			.build()
		return try {
			val credential = CredentialManager.create(context).getCredential(context, request).credential
			if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
				GoogleSignInResult.Token(GoogleIdTokenCredential.createFrom(credential.data).idToken)
			} else {
				GoogleSignInResult.UnexpectedResponse
			}
		} catch (e: GetCredentialCancellationException) {
			GoogleSignInResult.Cancelled
		} catch (e: NoCredentialException) {
			Log.w("LoginGoogle", "No Google credential available", e)
			GoogleSignInResult.NoAccount
		} catch (e: GetCredentialException) {
			Log.w("LoginGoogle", "Failed to get the Google credential: ${e.type}", e)
			GoogleSignInResult.Unavailable
		}
	}
}
