package br.com.curriculostar.resume.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.Resume;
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
	public List<ExperienceResponse> list(UUID profileId, UUID resumeId) {
		profileResume(profileId, resumeId);
		return experiences.listMostRecentFirst(resumeId).stream().map(ExperienceResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public ExperienceResponse search(UUID profileId, UUID resumeId, UUID id) {
		profileResume(profileId, resumeId);
		return ExperienceResponse.from(resumeExperience(resumeId, id));
	}

	@Transactional
	public ExperienceResponse create(UUID profileId, UUID resumeId, ExperienceData data) {
		Resume resume = profileResume(profileId, resumeId);
		resume.markAsUpdated();
		return ExperienceResponse.from(experiences.save(new Experience(resumeId, data)));
	}

	@Transactional
	public ExperienceResponse update(UUID profileId, UUID resumeId, UUID id, ExperienceData data) {
		Resume resume = profileResume(profileId, resumeId);
		Experience experience = resumeExperience(resumeId, id);
		experience.update(data);
		resume.markAsUpdated();
		return ExperienceResponse.from(experience);
	}

	@Transactional
	public void delete(UUID profileId, UUID resumeId, UUID id) {
		Resume resume = profileResume(profileId, resumeId);
		experiences.delete(resumeExperience(resumeId, id));
		resume.markAsUpdated();
	}

	private Resume profileResume(UUID profileId, UUID resumeId) {
		return resumes.findByIdAndProfileId(resumeId, profileId).orElseThrow(ResourceNotFoundException::new);
	}

	private Experience resumeExperience(UUID resumeId, UUID id) {
		return experiences.findByIdAndResumeId(id, resumeId).orElseThrow(ResourceNotFoundException::new);
	}
}
