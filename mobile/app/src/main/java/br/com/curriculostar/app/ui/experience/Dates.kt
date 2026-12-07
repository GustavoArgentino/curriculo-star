package br.com.curriculostar.app.ui.experience

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.curriculostar.app.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_AND_YEAR = DateTimeFormatter.ofPattern("MMM/yyyy", Locale.forLanguageTag("pt-BR"))
private val DAY_MONTH_YEAR = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun monthAndYear(data: String): String = runCatching { LocalDate.parse(data).format(MONTH_AND_YEAR) }.getOrDefault(data)

@Composable
fun describePeriod(start: String, end: String?): String =
	stringResource(R.string.experience_period, monthAndYear(start), end?.let(::monthAndYear) ?: stringResource(R.string.experience_current))

fun LocalDate.formatted(): String = format(DAY_MONTH_YEAR)

fun LocalDate.toMillisUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun dateFromMillisUtc(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
