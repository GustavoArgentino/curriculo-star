package br.com.curriculostar.resume.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.repository.ExperienceRepository;
import br.com.curriculostar.resume.repository.ResumeRepository;

@Service
public class ExperienceService {

	private final ResumeRepository resumes;
	private final ExperienceRepository experiences;

	public ExperienceService(ResumeRepository resumes, ExperienceRepository experiences) {
		this.resumes = resumes;
		this.experiences = experiences;
	}

	@Transactional(readOnly = true)
	public ExperienceResponse search(UUID profileId, UUID resumeId, UUID id) {
		checkResume(profileId, resumeId);
		return experiences.findByIdAndResumeId(id, resumeId)
				.map(ExperienceResponse::from)
				.orElseThrow(ResourceNotFoundException::new);
	}

	private void checkResume(UUID profileId, UUID resumeId) {
		if (!resumes.existsByIdAndProfileId(resumeId, profileId)) {
			throw new ResourceNotFoundException();
		}
	}
}
