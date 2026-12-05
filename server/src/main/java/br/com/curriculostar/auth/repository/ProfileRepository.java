package br.com.curriculostar.auth.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.auth.model.Profile;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {
}
