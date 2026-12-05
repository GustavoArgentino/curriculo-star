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

import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.service.ExperienceService;

@RestController
@RequestMapping("/resumes/{resumeId}/experiences")
public class ExperienceController {

	private final ExperienceService experiences;

	public ExperienceController(ExperienceService experiences) {
		this.experiences = experiences;
	}

	@GetMapping
	public List<ExperienceResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId) {
		return experiences.list(profileId(jwt), resumeId);
	}

	@GetMapping("/{id}")
	public ExperienceResponse search(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId,
			@PathVariable UUID id) {
		return experiences.search(profileId(jwt), resumeId, id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ExperienceResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId,
			@Valid @RequestBody ExperienceData data) {
		return experiences.create(profileId(jwt), resumeId, data);
	}

	@PutMapping("/{id}")
	public ExperienceResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId,
			@PathVariable UUID id, @Valid @RequestBody ExperienceData data) {
		return experiences.update(profileId(jwt), resumeId, id, data);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId, @PathVariable UUID id) {
		experiences.delete(profileId(jwt), resumeId, id);
	}

	private static UUID profileId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
