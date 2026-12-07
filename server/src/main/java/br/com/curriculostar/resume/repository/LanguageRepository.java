package br.com.curriculostar.resume.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.resume.model.Language;

public interface LanguageRepository extends JpaRepository<Language, UUID> {

	List<Language> findByResumeIdOrderByPosition(UUID resumeId);
}
