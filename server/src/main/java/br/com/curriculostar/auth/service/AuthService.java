package br.com.curriculostar.auth.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.auth.client.SupabaseAuthClient;
import br.com.curriculostar.auth.dto.LoginResponse;
import br.com.curriculostar.auth.dto.ProfileResponse;
import br.com.curriculostar.auth.dto.SupabaseSession;
import br.com.curriculostar.auth.model.Profile;
import br.com.curriculostar.auth.repository.ProfileRepository;
import br.com.curriculostar.core.exception.ResourceNotFoundException;

@Service
public class AuthService {

	private final SupabaseAuthClient supabase;
	private final ProfileRepository profiles;

	public AuthService(SupabaseAuthClient supabase, ProfileRepository profiles) {
		this.supabase = supabase;
		this.profiles = profiles;
	}

	@Transactional
	public LoginResponse signInWithGoogle(String idToken) {
		SupabaseSession session = supabase.exchangeGoogleIdToken(idToken);
		Profile profile = profiles.findById(session.userId())
				.map(existing -> {
					existing.update(session.name(), session.email());
					return existing;
				})
				.orElseGet(() -> profiles.save(new Profile(session.userId(), session.name(), session.email())));
		return new LoginResponse(session.accessToken(), session.expiresAt(), ProfileResponse.from(profile));
	}

	@Transactional(readOnly = true)
	public ProfileResponse fetchProfile(UUID profileId) {
		return profiles.findById(profileId)
				.map(ProfileResponse::from)
				.orElseThrow(ResourceNotFoundException::new);
	}
}
