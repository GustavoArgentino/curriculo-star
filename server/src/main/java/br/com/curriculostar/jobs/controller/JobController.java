package br.com.curriculostar.jobs.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.jobs.dto.JobResponse;
import br.com.curriculostar.jobs.dto.JobSearchResponse;
import br.com.curriculostar.jobs.service.JobService;

@RestController
public class JobController {

	private final JobService jobs;

	public JobController(JobService jobs) {
		this.jobs = jobs;
	}

	@GetMapping("/jobs")
	public JobSearchResponse search(@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "") String city) {
		return jobs.search(keyword, city);
	}

	@GetMapping("/jobs/{id}")
	public JobResponse detail(@PathVariable UUID id) {
		return jobs.detail(id);
	}
}
