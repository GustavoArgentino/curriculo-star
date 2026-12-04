package br.com.curriculostar.app.ui.jobs

import br.com.curriculostar.app.data.job.dto.JobPosting
import java.text.NumberFormat
import java.util.Locale

private val BRL: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).apply {
	maximumFractionDigits = 0
}

fun JobPosting.formattedSalary(): String? {
	val min = minSalary?.takeIf { it > 0 }
	val max = maxSalary?.takeIf { it > 0 }
	return when {
		min != null && max != null && min != max -> "${BRL.format(min)} a ${BRL.format(max)}"
		min != null -> BRL.format(min)
		max != null -> BRL.format(max)
		else -> null
	}
}

fun JobPosting.companyAndCity(): String? =
	listOfNotNull(company, city).takeIf { it.isNotEmpty() }?.joinToString(" · ")
