package br.com.curriculostar.app.ui.education

enum class EducationField(val apiNames: Set<String>, val limit: Int = 0) {
	INSTITUTION(setOf("institution"), 120),
	COURSE(setOf("course"), 120),
	LEVEL(setOf("level")),
	START_DATE(setOf("startDate")),
	END_DATE(setOf("endDate", "periodValid"));

	companion object {
		fun fromApiName(name: String): EducationField? = entries.firstOrNull { name in it.apiNames }
	}
}
