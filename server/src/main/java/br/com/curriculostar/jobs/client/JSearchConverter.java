package br.com.curriculostar.jobs.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.curriculostar.jobs.dto.ExternalJob;

public final class JSearchConverter {

	public static final String SOURCE = "JSEARCH";
	private static final String MONTHLY = "MONTH";

	private JSearchConverter() {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Response(Data data) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Data(List<Job> jobs) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Job(
			@JsonProperty("job_uid") String uid,
			@JsonProperty("job_title") String title,
			@JsonProperty("employer_name") String employer,
			@JsonProperty("job_location") String location,
			@JsonProperty("job_city") String city,
			@JsonProperty("job_min_salary") BigDecimal minSalary,
			@JsonProperty("job_max_salary") BigDecimal maxSalary,
			@JsonProperty("job_salary_period") String salaryPeriod,
			@JsonProperty("job_description") String description,
			@JsonProperty("job_apply_link") String applyLink,
			@JsonProperty("job_google_link") String listingLink,
			@JsonProperty("job_posted_at_datetime_utc") String postedAt) {
	}

	public static List<ExternalJob> convert(Response response) {
		if (response == null || response.data() == null || response.data().jobs() == null) {
			return List.of();
		}
		return response.data().jobs().stream()
				.filter(Objects::nonNull)
				.map(JSearchConverter::job)
				.flatMap(Optional::stream)
				.toList();
	}

	private static Optional<ExternalJob> job(Job job) {
		String id = text(job.uid());
		String title = text(job.title());
		String link = firstFilled(job.applyLink(), job.listingLink());
		if (id == null || title == null || link == null) {
			return Optional.empty();
		}
		boolean monthly = job.salaryPeriod() == null || MONTHLY.equalsIgnoreCase(job.salaryPeriod().strip());
		return Optional.of(new ExternalJob(SOURCE, id, title, text(job.employer()),
				firstFilled(job.location(), job.city()), monthly ? job.minSalary() : null,
				monthly ? job.maxSalary() : null, text(job.description()), link, date(job.postedAt())));
	}

	private static String firstFilled(String preferred, String fallback) {
		String chosen = text(preferred);
		return chosen != null ? chosen : text(fallback);
	}

	private static String text(String raw) {
		if (raw == null) {
			return null;
		}
		String clean = raw.strip();
		return clean.isEmpty() ? null : clean;
	}

	private static Instant date(String value) {
		if (value == null) {
			return null;
		}
		try {
			return Instant.parse(value);
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}
