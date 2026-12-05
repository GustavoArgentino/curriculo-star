package br.com.curriculostar.app.data.session

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionStore: SessionStore) : Interceptor {

	override fun intercept(chain: Interceptor.Chain): Response {
		val token = sessionStore.currentToken()
		val request = if (token == null) {
			chain.request()
		} else {
			chain.request().newBuilder().header("Authorization", "Bearer $token").build()
		}
		val response = chain.proceed(request)
		if (token != null && response.code == 401) {
			runBlocking { sessionStore.expire(token) }
		}
		return response
	}
}

private fun SessionStore.currentToken(): String? = (state.value as? SessionState.LoggedIn)?.session?.accessToken
