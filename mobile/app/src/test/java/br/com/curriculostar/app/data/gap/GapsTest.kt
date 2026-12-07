package br.com.curriculostar.app.data.gap

import br.com.curriculostar.app.data.course.dto.Course
import br.com.curriculostar.app.data.course.dto.CourseData
import br.com.curriculostar.app.data.education.dto.Education
import br.com.curriculostar.app.data.experience.dto.Experience
import br.com.curriculostar.app.data.gap.dto.Gap
import br.com.curriculostar.app.data.language.dto.Language
import br.com.curriculostar.app.data.language.dto.LanguageData
import br.com.curriculostar.app.data.language.dto.LanguageLevel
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
	fun `finds the gaps of every list and points to their cards`() {
		val detail = ResumeDetail(
			id = "c1",
			data = sampleData().copy(objective = "Atuar em [qual área?]"),
			experiences = listOf(Experience("e1", sampleExperience("IFSP").copy(description = "Com isso, [qual foi o efeito?]"))),
			educations = listOf(Education("f1", sampleEducation("[qual escola?]"))),
			languages = listOf(Language("l1", LanguageData("[qual idioma?]", LanguageLevel.BASIC))),
			courses = listOf(Course("c1", CourseData("Excel [qual nível?]", "[qual escola?]", 2024, null))),
			updatedAt = "2026-12-01T12:00:00Z",
		)

		assertEquals(
			listOf(
				Gap("Currículo", field = "Objetivo", excerpt = "[qual área?]"),
				Gap("Desenvolvedor — IFSP", "e1", "O que você fazia", "[qual foi o efeito?]"),
				Gap("Informática — [qual escola?]", "f1", "Instituição", "[qual escola?]"),
				Gap("Excel [qual nível?]", "c1", "Nome do curso", "[qual nível?]"),
				Gap("Excel [qual nível?]", "c1", "Instituição", "[qual escola?]"),
				Gap("[qual idioma?]", "l1", "Idioma", "[qual idioma?]"),
			),
			findGaps(detail),
		)
	}
}
