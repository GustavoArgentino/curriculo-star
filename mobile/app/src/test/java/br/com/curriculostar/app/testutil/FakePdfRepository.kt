package br.com.curriculostar.app.testutil

import br.com.curriculostar.app.data.NetworkError
import br.com.curriculostar.app.data.pdf.PdfFile
import br.com.curriculostar.app.data.pdf.PdfRepository

class FakePdfRepository : PdfRepository {

	val requests = mutableListOf<String>()
	var failure: NetworkError? = null

	override suspend fun download(resumeId: String): PdfFile {
		requests += resumeId
		failure?.let { throw it }
		return PdfFile(name = "Curriculo - Ana Souza - Estágio em TI.pdf", content = byteArrayOf(37, 80, 68, 70))
	}
}
