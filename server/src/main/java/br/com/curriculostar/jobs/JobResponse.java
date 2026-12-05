package br.com.curriculostar.jobs;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record JobResponse(
		UUID id,
		String title,
		String company,
		String city,
		BigDecimal minSalary,
		BigDecimal maxSalary,
		String summary,
		String url,
		Instant publishedAt,
		boolean saved) {

	static JobResponse from(JobPosting job, boolean saved) {
		return new JobResponse(job.getId(), job.getTitle(), job.getCompany(), job.getCity(),
				job.getMinSalary(), job.getMaxSalary(), job.getSummary(), job.getUrl(),
				job.getPublishedAt(), saved);
	}
}
