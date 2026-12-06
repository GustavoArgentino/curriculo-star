package br.com.curriculostar.app.data.resume.dto

import br.com.curriculostar.app.testutil.sampleData
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeDataTest {

	@Test
	fun `always sends the no formal experience option, even when it is off`() {
		val sent = Json.encodeToString(sampleData())

		assertTrue(sent.contains("\"noFormalExperience\":false"))
	}
}
