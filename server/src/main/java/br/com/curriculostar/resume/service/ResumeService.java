package br.com.curriculostar.resume.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ExperienceRequest;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.dto.ResumeRequest;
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
		Resume resume = findForProfile(profileId, id);
		return ResumeDetail.from(resume, experiences.findByResumeIdOrderByPosition(id));
	}

	@Transactional
	public ResumeDetail create(UUID profileId, ResumeRequest request) {
		Resume resume = resumes.save(new Resume(profileId, request.data()));
		return ResumeDetail.from(resume, saveExperiences(resume, request.experiences()));
	}

	@Transactional
	public ResumeDetail update(UUID profileId, UUID id, ResumeRequest request) {
		Resume resume = findForProfile(profileId, id);
		resume.update(request.data());
		return ResumeDetail.from(resume, saveExperiences(resume, request.experiences()));
	}

	@Transactional
	public ResumeDetail duplicate(UUID profileId, UUID id) {
		Resume original = findForProfile(profileId, id);
		Resume copy = resumes.save(new Resume(profileId, original.data().asCopy()));
		List<Experience> copies = experiences.saveAll(experiences.findByResumeIdOrderByPosition(id).stream()
				.map(experience -> experience.copyFor(copy.getId()))
				.toList());
		return ResumeDetail.from(copy, copies);
	}

	@Transactional
	public void delete(UUID profileId, UUID id) {
		resumes.delete(findForProfile(profileId, id));
	}

	private List<Experience> saveExperiences(Resume resume, List<ExperienceRequest> sent) {
		Reconciliation<Experience, ExperienceRequest> reconciliation = ListReconciliation.reconcile(
				experiences.findByResumeIdOrderByPosition(resume.getId()), Experience::getId, sent,
				ExperienceRequest::id);
		experiences.deleteAll(reconciliation.removed());
		List<Experience> saved = new ArrayList<>();
		for (ReconciledItem<Experience, ExperienceRequest> item : reconciliation.items()) {
			int position = saved.size();
			if (item.saved() == null) {
				saved.add(new Experience(resume.getId(), item.sent().data(), position));
			} else {
				item.saved().update(item.sent().data(), position);
				saved.add(item.saved());
			}
		}
		return experiences.saveAll(saved);
	}

	private Resume findForProfile(UUID profileId, UUID id) {
		return resumes.findByIdAndProfileId(id, profileId).orElseThrow(ResourceNotFoundException::new);
	}
}
