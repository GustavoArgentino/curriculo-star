package br.com.curriculostar.resume.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import br.com.curriculostar.resume.dto.ResumeRequest;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.dto.ResumeSummary;
import br.com.curriculostar.resume.service.ResumeService;

@RestController
@RequestMapping("/resumes")
public class ResumeController {

	private final ResumeService resumes;

	public ResumeController(ResumeService resumes) {
		this.resumes = resumes;
	}

	@GetMapping
	public List<ResumeSummary> list(@AuthenticationPrincipal Jwt jwt) {
		return resumes.list(profileId(jwt));
	}

	@GetMapping("/{id}")
	public ResumeDetail search(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return resumes.search(profileId(jwt), id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResumeDetail create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ResumeRequest request) {
		return resumes.create(profileId(jwt), request);
	}

	@PutMapping("/{id}")
	public ResumeDetail update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
			@Valid @RequestBody ResumeRequest request) {
		return resumes.update(profileId(jwt), id, request);
	}

	@PostMapping("/{id}/duplicate")
	@ResponseStatus(HttpStatus.CREATED)
	public ResumeDetail duplicate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return resumes.duplicate(profileId(jwt), id);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		resumes.delete(profileId(jwt), id);
	}

	private static UUID profileId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
