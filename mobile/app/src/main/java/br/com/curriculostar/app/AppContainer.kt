package br.com.curriculostar.app

import br.com.curriculostar.app.data.status.RemoteStatusRepository
import br.com.curriculostar.app.data.status.StatusApi
import br.com.curriculostar.app.data.status.StatusRepository
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(serverUrl: String = BuildConfig.SERVER_URL) {

	private val json = Json { ignoreUnknownKeys = true }

	private val okHttp = OkHttpClient.Builder()
		.connectTimeout(10, TimeUnit.SECONDS)
		.readTimeout(30, TimeUnit.SECONDS)
		.build()

	private val retrofit = Retrofit.Builder()
		.baseUrl(serverUrl)
		.client(okHttp)
		.addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
		.build()

	val statusRepository: StatusRepository =
		RemoteStatusRepository(retrofit.create(StatusApi::class.java), json)
}
