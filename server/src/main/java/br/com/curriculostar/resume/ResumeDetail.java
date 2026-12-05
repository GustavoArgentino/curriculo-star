package br.com.curriculostar.resume;

import java.time.Instant;
import java.util.UUID;

public record ResumeDetail(UUID id, ResumeData data, Instant updatedAt) {

	static ResumeDetail from(Resume resume) {
		return new ResumeDetail(resume.getId(), resume.data(), resume.getUpdatedAt());
	}
}
