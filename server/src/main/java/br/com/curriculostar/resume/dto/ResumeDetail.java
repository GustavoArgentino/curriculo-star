package br.com.curriculostar.resume.dto;

import java.time.Instant;
import java.util.UUID;

import br.com.curriculostar.resume.model.Resume;

public record ResumeDetail(UUID id, ResumeData data, Instant updatedAt) {

	public static ResumeDetail from(Resume resume) {
		return new ResumeDetail(resume.getId(), resume.data(), resume.getUpdatedAt());
	}
}
