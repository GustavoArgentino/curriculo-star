package br.com.curriculostar.app.ui.experience

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_AND_YEAR = DateTimeFormatter.ofPattern("MMM/yyyy", Locale.forLanguageTag("pt-BR"))
private val DAY_MONTH_YEAR = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun describePeriod(start: String, end: String?): String {
	val startText = runCatching { LocalDate.parse(start).format(MONTH_AND_YEAR) }.getOrDefault(start)
	val endText = end?.let { runCatching { LocalDate.parse(it).format(MONTH_AND_YEAR) }.getOrDefault(it) } ?: "atual"
	return "$startText – $endText"
}

fun LocalDate.formatted(): String = format(DAY_MONTH_YEAR)

fun LocalDate.toMillisUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun dateFromMillisUtc(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
