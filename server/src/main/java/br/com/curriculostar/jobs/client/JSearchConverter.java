package br.com.curriculostar.jobs.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.curriculostar.jobs.dto.ExternalJob;

public final class JSearchConverter {

	public static final String SOURCE = "JSEARCH";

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
			@JsonProperty("job_description") String description,
			@JsonProperty("job_apply_link") String applyLink,
			@JsonProperty("job_google_link") String listingLink,
			@JsonProperty("job_posted_at_datetime_utc") String postedAt) {
	}

	public static List<ExternalJob> converter(Response response) {
		if (response == null || response.data() == null || response.data().jobs() == null) {
			return List.of();
		}
		return response.data().jobs().stream()
				.filter(Objects::nonNull)
				.filter(job -> filled(job.uid()) && filled(job.title()) && link(job) != null)
				.map(JSearchConverter::job)
				.toList();
	}

	private static ExternalJob job(Job job) {
		return new ExternalJob(SOURCE, job.uid().strip(), text(job.title()), text(job.employer()),
				firstFilled(job.location(), job.city()), job.minSalary(), job.maxSalary(), text(job.description()),
				link(job), date(job.postedAt()));
	}

	private static String link(Job job) {
		return firstFilled(job.applyLink(), job.listingLink());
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

	private static boolean filled(String value) {
		return value != null && !value.isBlank();
	}
}
