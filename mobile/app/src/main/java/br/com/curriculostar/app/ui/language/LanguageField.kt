package br.com.curriculostar.app.ui.language

enum class LanguageField(val apiName: String) {
	NAME("name"),
	LEVEL("level");

	companion object {
		fun fromApiName(name: String): LanguageField? = entries.firstOrNull { it.apiName == name }
	}
}
