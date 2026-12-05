package br.com.curriculostar.auth.controller;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.auth.dto.ProfileResponse;
import br.com.curriculostar.auth.repository.ProfileRepository;
import br.com.curriculostar.core.exception.ResourceNotFoundException;

@RestController
public class ProfileController {

	private final ProfileRepository profiles;

	public ProfileController(ProfileRepository profiles) {
		this.profiles = profiles;
	}

	@GetMapping("/profiles/me")
	@Transactional(readOnly = true)
	public ProfileResponse myProfile(@AuthenticationPrincipal Jwt jwt) {
		return profiles.findById(UUID.fromString(jwt.getSubject()))
				.map(ProfileResponse::from)
				.orElseThrow(ResourceNotFoundException::new);
	}
}
