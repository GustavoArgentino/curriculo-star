package br.com.curriculostar.jobs.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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
	private static final String ANY_JOB = "vagas";
	private static final String IN_CITY = " em ";

	private final JobSource source;
	private final JobRepository jobs;
	private final TransactionTemplate transaction;

	public JobService(JobSource source, JobRepository jobs, TransactionTemplate transaction) {
		this.source = source;
		this.jobs = jobs;
		this.transaction = transaction;
	}

	public JobSearchResponse search(UUID profileId, String keyword, String city) {
		List<ExternalJob> found;
		try {
			found = source.search(phrase(keyword, city));
		} catch (JobSourceUnavailableException e) {
			log.warn("External job search failed: {}", e.getMessage());
			List<JobResponse> stored = searchStored(profileId, keyword, city);
			if (stored.isEmpty()) {
				throw e;
			}
			return new JobSearchResponse(stored, true);
		}
		if (found.isEmpty()) {
			List<JobResponse> stored = searchStored(profileId, keyword, city);
			return new JobSearchResponse(stored, !stored.isEmpty());
		}
		return new JobSearchResponse(storeWithRetry(profileId, found), false);
	}

	@Transactional(readOnly = true)
	public JobResponse detail(UUID profileId, UUID id) {
		JobPosting job = jobs.findById(id).orElseThrow(ResourceNotFoundException::new);
		return JobResponse.from(job, jobs.isSaved(profileId, id));
	}

	@Transactional
	public void save(UUID profileId, UUID id) {
		if (!jobs.existsById(id)) {
			throw new ResourceNotFoundException();
		}
		jobs.save(profileId, id);
	}

	@Transactional
	public void removeSaved(UUID profileId, UUID id) {
		jobs.removeSaved(profileId, id);
	}

	@Transactional(readOnly = true)
	public List<JobResponse> saved(UUID profileId) {
		return jobs.savedBy(profileId).stream().map(job -> JobResponse.from(job, true)).toList();
	}

	private List<JobResponse> storeWithRetry(UUID profileId, List<ExternalJob> found) {
		try {
			return transaction.execute(status -> respond(profileId, store(found)));
		} catch (DataIntegrityViolationException concurrentWrite) {
			return transaction.execute(status -> respond(profileId, store(found)));
		}
	}

	private List<JobPosting> store(List<ExternalJob> found) {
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
		return jobs.saveAllAndFlush(toStore.values());
	}

	private List<JobResponse> searchStored(UUID profileId, String keyword, String city) {
		List<String> words = words(keyword);
		String searchedCity = mainCity(city);
		List<JobResponse> found = transaction.execute(status -> respond(profileId, jobs
				.findByOrderByUpdatedAtDesc(Limit.of(STORED_QUERIED))
				.stream()
				.filter(job -> matches(job, words, searchedCity))
				.limit(SEARCH_LIMIT)
				.toList()));
		return found == null ? List.of() : found;
	}

	private List<JobResponse> respond(UUID profileId, List<JobPosting> list) {
		if (list.isEmpty()) {
			return List.of();
		}
		Set<UUID> saved = new HashSet<>(jobs.savedIds(profileId, list.stream().map(JobPosting::getId).toList()));
		return list.stream().map(job -> JobResponse.from(job, saved.contains(job.getId()))).toList();
	}

	private static boolean matches(JobPosting job, List<String> words, String city) {
		String text = normalized(job.getTitle() + " " + Objects.requireNonNullElse(job.getDescription(), ""));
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

	private static String phrase(String keyword, String city) {
		String what = keyword == null || keyword.isBlank() ? ANY_JOB : keyword.strip();
		return city == null || city.isBlank() ? what : what + IN_CITY + city.strip();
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
