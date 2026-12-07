package br.com.curriculostar.jobs.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

import org.springframework.web.util.HtmlUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.curriculostar.jobs.dto.ExternalJob;

public final class AdzunaConverter {

	public static final String SOURCE = "ADZUNA";

	private AdzunaConverter() {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Response(List<Result> results) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Result(
			String id,
			String title,
			Name company,
			Name location,
			@JsonProperty("salary_min") BigDecimal salaryMin,
			@JsonProperty("salary_max") BigDecimal salaryMax,
			String description,
			@JsonProperty("redirect_url") String redirectUrl,
			String created) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Name(@JsonProperty("display_name") String displayName) {
	}

	public static List<ExternalJob> converter(Response response) {
		if (response == null || response.results() == null) {
			return List.of();
		}
		return response.results().stream()
				.filter(Objects::nonNull)
				.filter(r -> filled(r.id()) && filled(r.title()) && filled(r.redirectUrl()))
				.map(AdzunaConverter::job)
				.toList();
	}

	private static ExternalJob job(Result r) {
		return new ExternalJob(SOURCE, r.id().strip(), text(r.title()), name(r.company()), name(r.location()),
				r.salaryMin(), r.salaryMax(), text(r.description()), r.redirectUrl().strip(), data(r.created()));
	}

	private static String name(Name name) {
		return name == null ? null : text(name.displayName());
	}

	private static String text(String raw) {
		if (raw == null) {
			return null;
		}
		String clean = HtmlUtils.htmlUnescape(raw.replaceAll("<[^>]*>", " ")).replaceAll("\\s+", " ").strip();
		return clean.isEmpty() ? null : clean;
	}

	private static Instant data(String value) {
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
