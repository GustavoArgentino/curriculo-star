package br.com.curriculostar.auth.client;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.curriculostar.auth.config.SupabaseProperties;
import br.com.curriculostar.auth.dto.SupabaseSession;
import br.com.curriculostar.auth.exception.GoogleLoginRejectedException;
import br.com.curriculostar.core.exception.ServiceUnavailableException;

@Component
public class SupabaseAuthClient {

	private final RestClient restClient;

	public SupabaseAuthClient(SupabaseProperties supabase) {
		this.restClient = RestClient.builder()
				.baseUrl(supabase.urlAuth())
				.defaultHeader("apikey", supabase.publicKey())
				.build();
	}

	public SupabaseSession exchangeGoogleIdToken(String idToken) {
		TokenResponse response;
		try {
			response = restClient.post()
					.uri("/token?grant_type=id_token")
					.contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("provider", "google", "id_token", idToken))
					.retrieve()
					.body(TokenResponse.class);
		} catch (HttpClientErrorException e) {
			throw new GoogleLoginRejectedException(e);
		} catch (ResourceAccessException | RestClientResponseException e) {
			throw new ServiceUnavailableException("O serviço de login não está respondendo.", e);
		}
		if (response == null || response.user() == null) {
			throw new ServiceUnavailableException("O serviço de login respondeu de forma inesperada.", null);
		}
		return new SupabaseSession(
				response.accessToken(),
				Instant.ofEpochSecond(response.expiresAt()),
				response.user().id(),
				response.user().email(),
				response.user().displayName());
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record TokenResponse(
			@JsonProperty("access_token") String accessToken,
			@JsonProperty("expires_at") long expiresAt,
			@JsonProperty("user") SupabaseUser user) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record SupabaseUser(
			@JsonProperty("id") UUID id,
			@JsonProperty("email") String email,
			@JsonProperty("user_metadata") Map<String, Object> metadata) {

		String displayName() {
			if (metadata != null) {
				for (String key : new String[] { "full_name", "name" }) {
					if (metadata.get(key) instanceof String name && !name.isBlank()) {
						return name;
					}
				}
			}
			return email;
		}
	}
}
