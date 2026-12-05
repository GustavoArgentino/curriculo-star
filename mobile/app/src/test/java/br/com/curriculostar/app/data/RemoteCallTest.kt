package br.com.curriculostar.app.data

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

class RemoteCallTest {

	@Serializable
	data class Greeting(val text: String)

	interface GreetingApi {
		@GET("greeting")
		suspend fun greeting(): Greeting
	}

	private val json = Json { ignoreUnknownKeys = true }
	private val server = MockWebServer()
	private lateinit var api: GreetingApi

	@Before
	fun setUp() {
		server.start()
		api = Retrofit.Builder()
			.baseUrl(server.url("/"))
			.addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
			.build()
			.create(GreetingApi::class.java)
	}

	@After
	fun tearDown() {
		server.shutdown()
	}

	private suspend fun failureOf(call: suspend () -> Any): NetworkError {
		try {
			call()
		} catch (e: NetworkError) {
			return e
		}
		throw AssertionError("expected a NetworkError")
	}

	@Test
	fun `no connection becomes NoConnection`() = runTest {
		server.shutdown()

		val error = failureOf { remoteCall(json) { api.greeting() } }

		assertEquals(ErrorReason.NoConnection, error.reason)
	}

	@Test
	fun `problem detail keeps the message from the server`() = runTest {
		server.enqueue(
			MockResponse()
				.setResponseCode(409)
				.setHeader("Content-Type", "application/problem+json")
				.setBody("""{"status":409,"title":"Conflito","detail":"Esta vaga já está salva."}"""),
		)

		val error = failureOf { remoteCall(json) { api.greeting() } }

		assertEquals(ErrorReason.Server("Esta vaga já está salva."), error.reason)
	}

	@Test
	fun `invalid body becomes Unexpected`() = runTest {
		server.enqueue(MockResponse().setResponseCode(500).setBody("<html>erro</html>"))

		val error = failureOf { remoteCall(json) { api.greeting() } }

		assertEquals(ErrorReason.Unexpected, error.reason)
	}
}
