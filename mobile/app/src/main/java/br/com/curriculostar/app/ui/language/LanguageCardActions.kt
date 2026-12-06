package br.com.curriculostar.app.ui.language

import br.com.curriculostar.app.data.language.dto.LanguageLevel

interface LanguageCardActions {
	fun removeLanguage(key: Int)
	fun changeLanguageName(key: Int, name: String)
	fun chooseLanguageLevel(key: Int, level: LanguageLevel)
}
