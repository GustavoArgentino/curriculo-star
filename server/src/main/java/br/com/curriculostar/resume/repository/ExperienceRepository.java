package br.com.curriculostar.resume.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.resume.model.Experience;

public interface ExperienceRepository extends JpaRepository<Experience, UUID> {

	List<Experience> findByResumeIdOrderByPosition(UUID resumeId);

	Optional<Experience> findByIdAndResumeId(UUID id, UUID resumeId);
}
