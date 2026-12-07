package br.com.curriculostar.app.data.job.dto

import kotlinx.serialization.Serializable

@Serializable
data class JobSearch(val jobs: List<JobPosting>, val outdated: Boolean)
