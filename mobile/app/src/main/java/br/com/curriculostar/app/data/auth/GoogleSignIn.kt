package br.com.curriculostar.app.data.auth

import android.content.Context
import br.com.curriculostar.app.data.auth.dto.GoogleSignInResult

interface GoogleSignIn {
	suspend fun idToken(context: Context): GoogleSignInResult
}
