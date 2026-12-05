package br.com.curriculostar.auth.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import br.com.curriculostar.auth.dto.LoginGoogleRequest;
import br.com.curriculostar.auth.dto.LoginResponse;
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
}
