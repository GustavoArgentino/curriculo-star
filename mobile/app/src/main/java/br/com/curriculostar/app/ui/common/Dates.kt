package br.com.curriculostar.app.ui.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_AND_YEAR = DateTimeFormatter.ofPattern("MMM/yyyy", Locale.forLanguageTag("pt-BR"))
private val DAY_MONTH_YEAR = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun monthAndYear(data: String): String = runCatching { LocalDate.parse(data).format(MONTH_AND_YEAR) }.getOrDefault(data)

fun describePeriod(start: String, end: String?, currentLabel: String): String =
	"${monthAndYear(start)} – ${end?.let(::monthAndYear) ?: currentLabel}"

fun LocalDate.formatted(): String = format(DAY_MONTH_YEAR)

fun LocalDate.monthAndYear(): String = format(MONTH_AND_YEAR)

fun LocalDate.toMillisUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun dateFromMillisUtc(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
