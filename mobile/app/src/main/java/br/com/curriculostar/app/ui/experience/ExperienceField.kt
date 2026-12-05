package br.com.curriculostar.app.ui.experience

enum class ExperienceField(val apiNames: Set<String>, val limit: Int = 0) {
	TYPE(setOf("type")),
	ORGANIZATION(setOf("organization"), 120),
	ROLE(setOf("role"), 120),
	START_DATE(setOf("startDate")),
	END_DATE(setOf("endDate", "periodValid")),
	DESCRIPTION(setOf("description"), 2000);

	companion object {
		fun fromApiName(name: String): ExperienceField? = entries.firstOrNull { name in it.apiNames }
	}
}
