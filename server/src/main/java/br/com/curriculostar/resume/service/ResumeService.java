package br.com.curriculostar.resume.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.dto.ResumeSummary;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.Resume;
import br.com.curriculostar.resume.repository.ExperienceRepository;
import br.com.curriculostar.resume.repository.ResumeRepository;

@Service
public class ResumeService {

	private final ResumeRepository resumes;
	private final ExperienceRepository experiences;

	public ResumeService(ResumeRepository resumes, ExperienceRepository experiences) {
		this.resumes = resumes;
		this.experiences = experiences;
	}

	@Transactional(readOnly = true)
	public List<ResumeSummary> list(UUID profileId) {
		return resumes.findByProfileIdOrderByUpdatedAtDesc(profileId).stream()
				.map(ResumeSummary::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public ResumeDetail search(UUID profileId, UUID id) {
		return ResumeDetail.from(findForProfile(profileId, id));
	}

	@Transactional
	public ResumeDetail create(UUID profileId, ResumeData data) {
		return ResumeDetail.from(resumes.save(new Resume(profileId, data)));
	}

	@Transactional
	public ResumeDetail update(UUID profileId, UUID id, ResumeData data) {
		Resume resume = findForProfile(profileId, id);
		resume.update(data);
		return ResumeDetail.from(resume);
	}

	@Transactional
	public ResumeDetail duplicate(UUID profileId, UUID id) {
		Resume original = findForProfile(profileId, id);
		Resume copy = resumes.save(new Resume(profileId, original.data().asCopy()));
		experiences.saveAll(experiences.listMostRecentFirst(original.getId()).stream()
				.map(experience -> new Experience(copy.getId(), experience.data()))
				.toList());
		return ResumeDetail.from(copy);
	}

	@Transactional
	public void delete(UUID profileId, UUID id) {
		resumes.delete(findForProfile(profileId, id));
	}

	private Resume findForProfile(UUID profileId, UUID id) {
		return resumes.findByIdAndProfileId(id, profileId).orElseThrow(ResourceNotFoundException::new);
	}
}
