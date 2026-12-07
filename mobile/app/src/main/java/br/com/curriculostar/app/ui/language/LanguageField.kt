package br.com.curriculostar.app.ui.language

enum class LanguageField(val apiName: String, val limit: Int = 0) {
	NAME("name", 120),
	LEVEL("level");

	companion object {
		fun fromApiName(name: String): LanguageField? = entries.firstOrNull { it.apiName == name }
	}
}
