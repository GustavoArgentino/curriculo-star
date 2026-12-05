package br.com.curriculostar.auth;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.shared.ResourceNotFoundException;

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
