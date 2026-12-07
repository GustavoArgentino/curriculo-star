package br.com.curriculostar.auth.dto;

import java.util.UUID;

import br.com.curriculostar.auth.model.Profile;

public record ProfileResponse(UUID id, String name, String email) {

	public static ProfileResponse from(Profile profile) {
		return new ProfileResponse(profile.getId(), profile.getName(), profile.getEmail());
	}
}
