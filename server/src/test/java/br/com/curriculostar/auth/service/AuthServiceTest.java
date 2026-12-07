package br.com.curriculostar.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.curriculostar.auth.client.SupabaseAuthClient;
import br.com.curriculostar.auth.dto.LoginResponse;
import br.com.curriculostar.auth.dto.SupabaseSession;
import br.com.curriculostar.auth.exception.GoogleLoginRejectedException;
import br.com.curriculostar.auth.repository.ProfileRepository;

class AuthServiceTest {

	private final SupabaseAuthClient supabase = mock(SupabaseAuthClient.class);
	private final ProfileRepository profiles = mock(ProfileRepository.class);
	private final AuthService service = new AuthService(supabase, profiles);

	@Test
	void googleSignInSavesTheProfileAndReturnsTheSession() {
		UUID id = UUID.randomUUID();
		Instant expiresAt = Instant.parse("2026-12-08T12:00:00Z");
		when(supabase.exchangeGoogleIdToken("google-token"))
				.thenReturn(new SupabaseSession("access-token", expiresAt, id, "ana@email.com", "Ana"));

		LoginResponse response = service.signInWithGoogle("google-token");

		verify(profiles).saveOrUpdate(id, "Ana", "ana@email.com");
		assertThat(response.accessToken()).isEqualTo("access-token");
		assertThat(response.expiresAt()).isEqualTo(expiresAt);
		assertThat(response.profile().id()).isEqualTo(id);
		assertThat(response.profile().name()).isEqualTo("Ana");
		assertThat(response.profile().email()).isEqualTo("ana@email.com");
	}

	@Test
	void googleSignInRejectedDoesNotSaveTheProfile() {
		when(supabase.exchangeGoogleIdToken(any())).thenThrow(new GoogleLoginRejectedException(null));

		assertThatThrownBy(() -> service.signInWithGoogle("invalid-token"))
				.isInstanceOf(GoogleLoginRejectedException.class);
		verifyNoInteractions(profiles);
	}
}
