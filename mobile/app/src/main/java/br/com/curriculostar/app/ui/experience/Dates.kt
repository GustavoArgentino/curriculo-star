package br.com.curriculostar.app.ui.experience

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.curriculostar.app.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_AND_YEAR = DateTimeFormatter.ofPattern("MMM/yyyy", Locale.forLanguageTag("pt-BR"))

private fun monthAndYear(data: String): String = runCatching { LocalDate.parse(data).format(MONTH_AND_YEAR) }.getOrDefault(data)

@Composable
fun describePeriod(start: String, end: String?): String =
	stringResource(R.string.experience_period, monthAndYear(start), end?.let(::monthAndYear) ?: stringResource(R.string.experience_current))
