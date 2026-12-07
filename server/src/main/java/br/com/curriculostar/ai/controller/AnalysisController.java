package br.com.curriculostar.ai.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.ai.dto.AnalysisResponse;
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

	@GetMapping("/analyses/{id}")
	public AnalysisResponse search(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return analyses.search(profileId(jwt), id);
	}

	private static UUID profileId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
