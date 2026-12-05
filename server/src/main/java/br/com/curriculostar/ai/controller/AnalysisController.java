package br.com.curriculostar.ai.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.ai.dto.AnalysisResponse;
import br.com.curriculostar.ai.dto.CompatibilityScore;
import br.com.curriculostar.ai.service.AnalysisService;

@RestController
public class AnalysisController {

	private final AnalysisService analyses;

	public AnalysisController(AnalysisService analyses) {
		this.analyses = analyses;
	}

	@PostMapping("/resumes/{resumeId}/experiences/{experienceId}/improvements")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public AnalysisResponse requestImprovement(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId,
			@PathVariable UUID experienceId) {
		return analyses.requestStarImprovement(profileId(jwt), resumeId, experienceId);
	}

	@PostMapping("/resumes/{resumeId}/scores")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public AnalysisResponse requestScore(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId) {
		return analyses.requestResumeScore(profileId(jwt), resumeId);
	}

	@GetMapping("/resumes/{resumeId}/scores/latest")
	public ResponseEntity<AnalysisResponse> latestScore(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId) {
		return analyses.latestResumeScore(profileId(jwt), resumeId)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.noContent().build());
	}

	@PostMapping("/resumes/{resumeId}/jobs/{jobId}/compatibility")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public AnalysisResponse requestCompatibility(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID resumeId,
			@PathVariable UUID jobId) {
		return analyses.requestCompatibility(profileId(jwt), resumeId, jobId);
	}

	@GetMapping("/resumes/{resumeId}/jobs/{jobId}/compatibility/latest")
	public ResponseEntity<AnalysisResponse> latestCompatibility(@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID resumeId, @PathVariable UUID jobId) {
		return analyses.latestCompatibility(profileId(jwt), resumeId, jobId)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.noContent().build());
	}

	@GetMapping("/resumes/{resumeId}/compatibilities")
	public List<CompatibilityScore> compatibilityScores(@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID resumeId, @RequestParam(defaultValue = "") List<UUID> jobIds) {
		return analyses.compatibilityScores(profileId(jwt), resumeId, jobIds);
	}

	@GetMapping("/analyses/{id}")
	public AnalysisResponse search(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return analyses.search(profileId(jwt), id);
	}

	private static UUID profileId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
