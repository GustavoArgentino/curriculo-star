package br.com.curriculostar.jobs.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.core.exception.ServiceUnavailableException;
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

	private final JobSource source;
	private final JobRepository jobs;

	public JobService(JobSource source, JobRepository jobs) {
		this.source = source;
		this.jobs = jobs;
	}

	@Transactional
	public JobSearchResponse search(String keyword, String city) {
		List<ExternalJob> found;
		try {
			found = source.search(keyword, city);
		} catch (JobSourceUnavailableException e) {
			log.warn("External job search failed: {}", e.getMessage(), e.getCause());
			return stored(keyword, city, e.getMessage());
		}
		return new JobSearchResponse(store(found).stream().map(JobResponse::from).toList(), false);
	}

	@Transactional(readOnly = true)
	public JobResponse detail(UUID id) {
		return jobs.findById(id).map(JobResponse::from).orElseThrow(ResourceNotFoundException::new);
	}

	private List<JobPosting> store(List<ExternalJob> found) {
		Map<String, List<ExternalJob>> bySource = found.stream()
				.collect(Collectors.groupingBy(ExternalJob::source));
		Map<String, JobPosting> existing = bySource.entrySet().stream()
				.flatMap(input -> jobs.findBySourceAndExternalIdIn(input.getKey(),
						input.getValue().stream().map(ExternalJob::externalId).toList()).stream())
				.collect(Collectors.toMap(JobService::key, Function.identity()));
		Map<String, JobPosting> stored = new LinkedHashMap<>();
		for (ExternalJob external : found) {
			String key = external.source() + ":" + external.externalId();
			JobPosting job = existing.get(key);
			if (job == null) {
				job = JobPosting.fresh(external);
				existing.put(key, job);
			} else {
				job.updateWith(external);
			}
			stored.putIfAbsent(key, job);
		}
		return jobs.saveAll(stored.values());
	}

	private JobSearchResponse stored(String keyword, String city, String reason) {
		List<JobResponse> found = jobs
				.findStored(normalized(keyword), normalized(city), Limit.of(SEARCH_LIMIT))
				.stream()
				.map(JobResponse::from)
				.toList();
		if (found.isEmpty()) {
			throw new ServiceUnavailableException(reason + " Tente de novo mais tarde.", null);
		}
		return new JobSearchResponse(found, true);
	}

	private static String key(JobPosting job) {
		return job.getSource() + ":" + job.getExternalId();
	}

	private static String normalized(String text) {
		return text == null ? "" : text.strip().toLowerCase(Locale.ROOT);
	}
}
