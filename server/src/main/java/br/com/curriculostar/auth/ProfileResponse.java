package br.com.curriculostar.auth;

import java.util.UUID;

public record ProfileResponse(UUID id, String name, String email) {

	static ProfileResponse from(Profile profile) {
		return new ProfileResponse(profile.getId(), profile.getName(), profile.getEmail());
	}
}
