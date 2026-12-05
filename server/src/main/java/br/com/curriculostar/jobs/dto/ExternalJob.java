package br.com.curriculostar.jobs.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ExternalJob(
		String source,
		String externalId,
		String title,
		String company,
		String city,
		BigDecimal minSalary,
		BigDecimal maxSalary,
		String description,
		String url,
		Instant publishedAt) {
}
