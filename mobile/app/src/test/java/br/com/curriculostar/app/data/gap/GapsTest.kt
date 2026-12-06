package br.com.curriculostar.app.data.gap

import br.com.curriculostar.app.data.education.dto.Education
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.gap.dto.Gap
import br.com.curriculostar.app.data.resume.dto.ResumeDetail
import br.com.curriculostar.app.testutil.sampleData
import br.com.curriculostar.app.testutil.sampleEducation
import br.com.curriculostar.app.testutil.sampleExperience
import org.junit.Assert.assertEquals
import org.junit.Test

class GapsTest {

	@Test
	fun `counts the gaps of an experience for the card notice`() {
		val experience = sampleExperience("IFSP").copy(
			description = "Criei o app [para quem?]. Com isso, [qual foi o efeito?] e [em quanto tempo?]",
		)

		assertEquals(3, countGaps(experience))
		assertEquals(0, countGaps(sampleExperience("IFSP")))
	}

	@Test
	fun `finds the gaps of the education and points to its card`() {
		val detail = ResumeDetail(
			id = "c1",
			data = sampleData().copy(objective = "Atuar em [qual área?]"),
			experiences = listOf(Experience("e1", sampleExperience("IFSP"))),
			educations = listOf(Education("f1", sampleEducation("[qual escola?]"))),
			languages = emptyList(),
			updatedAt = "2026-12-01T12:00:00Z",
		)

		assertEquals(
			listOf(
				Gap("Currículo", field = "Objetivo", excerpt = "[qual área?]"),
				Gap("Informática — [qual escola?]", educationId = "f1", field = "Instituição", excerpt = "[qual escola?]"),
			),
			findGaps(detail),
		)
	}
}
