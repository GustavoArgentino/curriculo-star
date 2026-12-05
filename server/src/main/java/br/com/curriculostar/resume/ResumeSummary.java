package br.com.curriculostar.resume;

import java.time.Instant;
import java.util.UUID;

public record ResumeSummary(UUID id, String title, Instant updatedAt) {

	static ResumeSummary from(Resume resume) {
		return new ResumeSummary(resume.getId(), resume.getTitle(), resume.getUpdatedAt());
	}
}
