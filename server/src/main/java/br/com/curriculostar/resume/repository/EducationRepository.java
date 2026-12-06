package br.com.curriculostar.resume.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.resume.model.Education;

public interface EducationRepository extends JpaRepository<Education, UUID> {

	List<Education> findByResumeIdOrderByPosition(UUID resumeId);
}
