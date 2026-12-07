package br.com.curriculostar.auth.controller;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.auth.dto.ProfileResponse;
import br.com.curriculostar.auth.service.ProfileService;

@RestController
public class ProfileController {

	private final ProfileService profiles;

	public ProfileController(ProfileService profiles) {
		this.profiles = profiles;
	}

	@GetMapping("/profiles/me")
	public ProfileResponse myProfile(@AuthenticationPrincipal Jwt jwt) {
		return profiles.findById(UUID.fromString(jwt.getSubject()));
	}
}
