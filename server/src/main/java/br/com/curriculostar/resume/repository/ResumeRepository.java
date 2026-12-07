package br.com.curriculostar.resume.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.resume.model.Resume;

public interface ResumeRepository extends JpaRepository<Resume, UUID> {

	List<Resume> findByProfileIdOrderByUpdatedAtDesc(UUID profileId);

	Optional<Resume> findByIdAndProfileId(UUID id, UUID profileId);

	boolean existsByIdAndProfileId(UUID id, UUID profileId);
}
