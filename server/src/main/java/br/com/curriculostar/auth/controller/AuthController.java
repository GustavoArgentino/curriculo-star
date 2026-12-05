package br.com.curriculostar.auth.controller;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import br.com.curriculostar.auth.dto.LoginGoogleRequest;
import br.com.curriculostar.auth.dto.LoginResponse;
import br.com.curriculostar.auth.dto.ProfileResponse;
import br.com.curriculostar.auth.service.AuthService;

@RestController
public class AuthController {

	private final AuthService auth;

	public AuthController(AuthService auth) {
		this.auth = auth;
	}

	@PostMapping("/auth/google")
	public LoginResponse signInWithGoogle(@Valid @RequestBody LoginGoogleRequest request) {
		return auth.signInWithGoogle(request.idToken());
	}

	@GetMapping("/profiles/me")
	public ProfileResponse myProfile(@AuthenticationPrincipal Jwt jwt) {
		return auth.fetchProfile(UUID.fromString(jwt.getSubject()));
	}
}
