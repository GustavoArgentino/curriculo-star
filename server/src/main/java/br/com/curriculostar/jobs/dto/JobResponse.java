package br.com.curriculostar.jobs.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import br.com.curriculostar.jobs.model.JobPosting;

public record JobResponse(
		UUID id,
		String title,
		String company,
		String city,
		BigDecimal minSalary,
		BigDecimal maxSalary,
		String description,
		String url,
		Instant publishedAt,
		boolean saved) {

	public static JobResponse from(JobPosting job, boolean saved) {
		return new JobResponse(job.getId(), job.getTitle(), job.getCompany(), job.getCity(),
				job.getMinSalary(), job.getMaxSalary(), job.getDescription(), job.getUrl(),
				job.getPublishedAt(), saved);
	}
}
