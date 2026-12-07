package br.com.curriculostar.auth.service;

import org.springframework.stereotype.Service;

import br.com.curriculostar.auth.client.SupabaseAuthClient;
import br.com.curriculostar.auth.dto.LoginResponse;
import br.com.curriculostar.auth.dto.ProfileResponse;
import br.com.curriculostar.auth.dto.SupabaseSession;
import br.com.curriculostar.auth.repository.ProfileRepository;

@Service
public class AuthService {

	private final SupabaseAuthClient supabase;
	private final ProfileRepository profiles;

	public AuthService(SupabaseAuthClient supabase, ProfileRepository profiles) {
		this.supabase = supabase;
		this.profiles = profiles;
	}

	public LoginResponse signInWithGoogle(String idToken) {
		SupabaseSession session = supabase.exchangeGoogleIdToken(idToken);
		profiles.saveOrUpdate(session.userId(), session.name(), session.email());
		ProfileResponse profile = new ProfileResponse(session.userId(), session.name(), session.email());
		return new LoginResponse(session.accessToken(), session.expiresAt(), profile);
	}
}
