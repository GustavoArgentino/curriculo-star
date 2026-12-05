package br.com.curriculostar.auth;

import java.time.Instant;
import java.util.UUID;

public record SupabaseSession(String accessToken, Instant expiresAt, UUID userId, String email, String name) {
}
