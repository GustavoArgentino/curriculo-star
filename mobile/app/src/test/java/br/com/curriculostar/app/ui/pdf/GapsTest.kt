package br.com.curriculostar.app.ui.pdf

import br.com.curriculostar.app.data.gap.countGaps
import br.com.curriculostar.app.testutil.sampleExperience
import org.junit.Assert.assertEquals
import org.junit.Test

class GapsTest {

	@Test
	fun `counts the gaps of an experience for the card notice`() {
		val experience = sampleExperience("IFSP").copy(
			action = "Criei o app [para quem?]",
			result = "Com isso, [qual foi o efeito?] e [em quanto tempo?]",
		)

		assertEquals(3, countGaps(experience))
		assertEquals(0, countGaps(sampleExperience("IFSP")))
	}
}
