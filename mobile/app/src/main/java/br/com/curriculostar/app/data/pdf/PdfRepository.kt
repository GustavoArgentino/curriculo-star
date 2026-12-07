package br.com.curriculostar.app.data.pdf

import br.com.curriculostar.app.data.remoteCall
import java.net.URLDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming

class PdfFile(val name: String, val content: ByteArray)

interface PdfRepository {
	suspend fun download(resumeId: String): PdfFile
}

interface PdfApi {
	@Streaming
	@GET("resumes/{id}/pdf")
	suspend fun download(@Path("id") resumeId: String): Response<ResponseBody>
}

private const val DEFAULT_NAME = "Curriculo.pdf"

class RemotePdfRepository(private val api: PdfApi, private val json: Json) : PdfRepository {

	override suspend fun download(resumeId: String): PdfFile = remoteCall(json) {
		withContext(Dispatchers.IO) {
			val response = api.download(resumeId)
			if (!response.isSuccessful) throw HttpException(response)
			val body = requireNotNull(response.body())
			PdfFile(fileName(response.headers()["Content-Disposition"]), body.use { it.bytes() })
		}
	}

	private fun fileName(disposition: String?): String {
		val encoded = disposition?.substringAfter("filename*=UTF-8''", missingDelimiterValue = "")?.substringBefore(';')
		return encoded?.takeIf { it.isNotBlank() }?.let { URLDecoder.decode(it.replace("+", "%2B"), "UTF-8") } ?: DEFAULT_NAME
	}
}
