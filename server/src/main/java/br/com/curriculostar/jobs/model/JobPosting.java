package br.com.curriculostar.jobs.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import br.com.curriculostar.jobs.dto.ExternalJob;

@Entity
@Table(name = "jobs")
public class JobPosting {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, updatable = false)
	private String source;

	@Column(name = "external_id", nullable = false, updatable = false)
	private String externalId;

	@Column(nullable = false)
	private String title;

	private String company;

	private String city;

	@Column(name = "min_salary")
	private BigDecimal minSalary;

	@Column(name = "max_salary")
	private BigDecimal maxSalary;

	private String description;

	@Column(nullable = false)
	private String url;

	@Column(name = "published_at")
	private Instant publishedAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected JobPosting() {
	}

	public static JobPosting fresh(ExternalJob external) {
		JobPosting job = new JobPosting();
		job.source = external.source();
		job.externalId = external.externalId();
		job.updateWith(external);
		return job;
	}

	public void updateWith(ExternalJob external) {
		this.title = external.title();
		this.company = external.company();
		this.city = external.city();
		this.minSalary = external.minSalary();
		this.maxSalary = external.maxSalary();
		this.description = external.description();
		this.url = external.url();
		this.publishedAt = external.publishedAt();
		this.updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getSource() {
		return source;
	}

	public String getExternalId() {
		return externalId;
	}

	public String getTitle() {
		return title;
	}

	public String getCompany() {
		return company;
	}

	public String getCity() {
		return city;
	}

	public BigDecimal getMinSalary() {
		return minSalary;
	}

	public BigDecimal getMaxSalary() {
		return maxSalary;
	}

	public String getDescription() {
		return description;
	}

	public String getUrl() {
		return url;
	}

	public Instant getPublishedAt() {
		return publishedAt;
	}
}
