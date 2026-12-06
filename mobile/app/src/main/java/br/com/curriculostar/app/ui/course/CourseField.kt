package br.com.curriculostar.app.ui.course

enum class CourseField(val apiNames: Set<String>, val limit: Int = 0, val numeric: Boolean = false) {
	NAME(setOf("name"), 120),
	INSTITUTION(setOf("institution"), 120),
	YEAR(setOf("year"), numeric = true),
	HOURS(setOf("hours"), numeric = true);

	companion object {
		fun fromApiName(name: String): CourseField? = entries.firstOrNull { name in it.apiNames }
	}
}
