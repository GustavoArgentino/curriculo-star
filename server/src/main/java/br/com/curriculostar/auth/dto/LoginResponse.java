package br.com.curriculostar.auth.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginResponse(
		@JsonProperty("access_token") String accessToken,
		@JsonProperty("expires_at") Instant expiresAt,
		ProfileResponse profile) {
}
