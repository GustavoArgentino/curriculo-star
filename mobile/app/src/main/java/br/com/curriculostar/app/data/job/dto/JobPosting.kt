package br.com.curriculostar.app.data.job.dto

import kotlinx.serialization.Serializable

@Serializable
data class JobPosting(
	val id: String,
	val title: String,
	val company: String? = null,
	val city: String? = null,
	val minSalary: Double? = null,
	val maxSalary: Double? = null,
	val description: String? = null,
	val url: String,
	val publishedAt: String? = null,
	val saved: Boolean = false,
)
