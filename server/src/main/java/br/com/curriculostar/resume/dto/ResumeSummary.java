package br.com.curriculostar.resume.dto;

import java.time.Instant;
import java.util.UUID;

import br.com.curriculostar.resume.model.Resume;

public record ResumeSummary(UUID id, String title, Instant updatedAt) {

	public static ResumeSummary from(Resume resume) {
		return new ResumeSummary(resume.getId(), resume.getTitle(), resume.getUpdatedAt());
	}
}
