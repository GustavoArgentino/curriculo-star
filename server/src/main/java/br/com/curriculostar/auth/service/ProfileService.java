package br.com.curriculostar.auth.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.auth.dto.ProfileResponse;
import br.com.curriculostar.auth.repository.ProfileRepository;
import br.com.curriculostar.core.exception.ResourceNotFoundException;

@Service
public class ProfileService {

	private final ProfileRepository profiles;

	public ProfileService(ProfileRepository profiles) {
		this.profiles = profiles;
	}

	@Transactional(readOnly = true)
	public ProfileResponse findById(UUID id) {
		return profiles.findById(id)
				.map(ProfileResponse::from)
				.orElseThrow(ResourceNotFoundException::new);
	}
}
