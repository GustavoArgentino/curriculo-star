package br.com.curriculostar.jobs.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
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
	public JobSearchResponse search(@AuthenticationPrincipal Jwt jwt,
			@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "") String city) {
		return jobs.search(profileId(jwt), keyword, city);
	}

	@GetMapping("/jobs/saved")
	public List<JobResponse> saved(@AuthenticationPrincipal Jwt jwt) {
		return jobs.saved(profileId(jwt));
	}

	@GetMapping("/jobs/{id}")
	public JobResponse detail(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return jobs.detail(profileId(jwt), id);
	}

	@PutMapping("/jobs/{id}/saved")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void save(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		jobs.save(profileId(jwt), id);
	}

	@DeleteMapping("/jobs/{id}/saved")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeSaved(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		jobs.removeSaved(profileId(jwt), id);
	}

	private static UUID profileId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
