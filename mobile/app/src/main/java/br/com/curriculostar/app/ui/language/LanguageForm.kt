package br.com.curriculostar.app.ui.language

import br.com.curriculostar.app.data.language.dto.LanguageData
import br.com.curriculostar.app.data.language.dto.LanguageLevel

const val LANGUAGE_NAME_LIMIT = 60

data class LanguageForm(val name: String = "", val level: LanguageLevel? = null) {
	fun errors(): Map<LanguageField, String> = buildMap {
		if (name.isBlank()) put(LanguageField.NAME, "Informe o idioma.")
		else if (name.trim().length > LANGUAGE_NAME_LIMIT) put(LanguageField.NAME, "Use no máximo $LANGUAGE_NAME_LIMIT caracteres.")
		if (level == null) put(LanguageField.LEVEL, "Escolha o nível do idioma.")
	}

	fun toData() = LanguageData(name = name.trim(), level = requireNotNull(level))

	companion object {
		fun from(data: LanguageData) = LanguageForm(name = data.name, level = data.level)
	}
}
