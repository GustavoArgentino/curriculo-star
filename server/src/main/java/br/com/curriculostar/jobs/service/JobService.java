package br.com.curriculostar.jobs.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.jobs.client.JobSource;
import br.com.curriculostar.jobs.dto.ExternalJob;
import br.com.curriculostar.jobs.dto.JobResponse;
import br.com.curriculostar.jobs.dto.JobSearchResponse;
import br.com.curriculostar.jobs.exception.JobSourceUnavailableException;
import br.com.curriculostar.jobs.model.JobPosting;
import br.com.curriculostar.jobs.repository.JobRepository;

@Service
public class JobService {

	private static final Logger log = LoggerFactory.getLogger(JobService.class);
	private static final int SEARCH_LIMIT = 20;
	private static final int STORED_QUERIED = 500;
	private static final String ACCENT_MARKS = "\\p{M}";
	private static final String WORDS_SEPARATOR = "\\s+";
	private static final String CITY_SEPARATOR = "[,/-]";

	private final JobSource source;
	private final JobRepository jobs;
	private final TransactionTemplate transaction;

	public JobService(JobSource source, JobRepository jobs, TransactionTemplate transaction) {
		this.source = source;
		this.jobs = jobs;
		this.transaction = transaction;
	}

	public JobSearchResponse search(String keyword, String city) {
		List<ExternalJob> found;
		try {
			found = source.search(keyword, city);
		} catch (JobSourceUnavailableException e) {
			log.warn("External job search failed: {}", e.getMessage());
			return searchStored(keyword, city, e);
		}
		return new JobSearchResponse(storeWithRetry(found), false);
	}

	@Transactional(readOnly = true)
	public JobResponse detail(UUID id) {
		return jobs.findById(id).map(JobResponse::from).orElseThrow(ResourceNotFoundException::new);
	}

	private List<JobResponse> storeWithRetry(List<ExternalJob> found) {
		try {
			return transaction.execute(status -> store(found));
		} catch (DataIntegrityViolationException concurrentWrite) {
			return transaction.execute(status -> store(found));
		}
	}

	private List<JobResponse> store(List<ExternalJob> found) {
		Map<String, List<ExternalJob>> bySource = found.stream()
				.collect(Collectors.groupingBy(ExternalJob::source));
		Map<String, JobPosting> existing = bySource.entrySet().stream()
				.flatMap(input -> jobs.findBySourceAndExternalIdIn(input.getKey(),
						input.getValue().stream().map(ExternalJob::externalId).toList()).stream())
				.collect(Collectors.toMap(job -> key(job.getSource(), job.getExternalId()), Function.identity()));
		Map<String, JobPosting> toStore = new LinkedHashMap<>();
		for (ExternalJob external : found) {
			String key = key(external.source(), external.externalId());
			JobPosting job = existing.get(key);
			if (job == null) {
				job = JobPosting.fresh(external);
				existing.put(key, job);
			} else {
				job.updateWith(external);
			}
			toStore.putIfAbsent(key, job);
		}
		return jobs.saveAllAndFlush(toStore.values()).stream().map(JobResponse::from).toList();
	}

	private JobSearchResponse searchStored(String keyword, String city,
			JobSourceUnavailableException failure) {
		List<String> words = words(keyword);
		String searchedCity = mainCity(city);
		List<JobResponse> found = transaction.execute(status -> jobs
				.findByOrderByUpdatedAtDesc(Limit.of(STORED_QUERIED))
				.stream()
				.filter(job -> matches(job, words, searchedCity))
				.limit(SEARCH_LIMIT)
				.map(JobResponse::from)
				.toList());
		if (found == null || found.isEmpty()) {
			throw failure;
		}
		return new JobSearchResponse(found, true);
	}

	private static boolean matches(JobPosting job, List<String> words, String city) {
		String text = normalized(job.getTitle() + " " + Objects.requireNonNullElse(job.getSummary(), ""));
		return words.stream().allMatch(text::contains)
				&& normalized(Objects.requireNonNullElse(job.getCity(), "")).contains(city);
	}

	private static List<String> words(String keyword) {
		return Arrays.stream(normalized(keyword).split(WORDS_SEPARATOR))
				.filter(word -> !word.isBlank())
				.toList();
	}

	private static String mainCity(String city) {
		return normalized(city).split(CITY_SEPARATOR)[0].strip();
	}

	private static String key(String source, String externalId) {
		return source + ":" + externalId;
	}

	private static String normalized(String text) {
		String withoutAccents = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
				.replaceAll(ACCENT_MARKS, "");
		return withoutAccents.strip().toLowerCase(Locale.ROOT);
	}
}
