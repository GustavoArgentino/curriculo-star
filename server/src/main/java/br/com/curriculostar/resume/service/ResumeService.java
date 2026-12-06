package br.com.curriculostar.resume.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.resume.dto.ItemRequest;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.dto.ResumeRequest;
import br.com.curriculostar.resume.dto.ResumeSummary;
import br.com.curriculostar.resume.model.Course;
import br.com.curriculostar.resume.model.Education;
import br.com.curriculostar.resume.model.Experience;
import br.com.curriculostar.resume.model.Language;
import br.com.curriculostar.resume.model.Resume;
import br.com.curriculostar.resume.model.ResumeItem;
import br.com.curriculostar.resume.repository.CourseRepository;
import br.com.curriculostar.resume.repository.EducationRepository;
import br.com.curriculostar.resume.repository.ExperienceRepository;
import br.com.curriculostar.resume.repository.LanguageRepository;
import br.com.curriculostar.resume.repository.ResumeRepository;

@Service
public class ResumeService {

	private final ResumeRepository resumes;
	private final ExperienceRepository experiences;
	private final EducationRepository educations;
	private final LanguageRepository languages;
	private final CourseRepository courses;

	public ResumeService(ResumeRepository resumes, ExperienceRepository experiences,
			EducationRepository educations, LanguageRepository languages, CourseRepository courses) {
		this.resumes = resumes;
		this.experiences = experiences;
		this.educations = educations;
		this.languages = languages;
		this.courses = courses;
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
		return ResumeDetail.from(resume, experiences.findByResumeIdOrderByPosition(id),
				educations.findByResumeIdOrderByPosition(id), languages.findByResumeIdOrderByPosition(id),
				courses.findByResumeIdOrderByPosition(id));
	}

	@Transactional
	public ResumeDetail create(UUID profileId, ResumeRequest request) {
		Resume resume = resumes.save(new Resume(profileId, request.dataToSave()));
		return saveLists(resume, request);
	}

	@Transactional
	public ResumeDetail update(UUID profileId, UUID id, ResumeRequest request) {
		Resume resume = findForProfile(profileId, id);
		resume.update(request.dataToSave());
		return saveLists(resume, request);
	}

	@Transactional
	public ResumeDetail duplicate(UUID profileId, UUID id) {
		Resume original = findForProfile(profileId, id);
		Resume copy = resumes.save(new Resume(profileId, original.data().asCopy()));
		List<Experience> experienceCopies = experiences.saveAll(experiences.findByResumeIdOrderByPosition(id).stream()
				.map(experience -> experience.copyFor(copy.getId()))
				.toList());
		List<Education> educationCopies = educations.saveAll(educations.findByResumeIdOrderByPosition(id).stream()
				.map(education -> education.copyFor(copy.getId()))
				.toList());
		List<Language> languageCopies = languages.saveAll(languages.findByResumeIdOrderByPosition(id).stream()
				.map(language -> language.copyFor(copy.getId()))
				.toList());
		List<Course> courseCopies = courses.saveAll(courses.findByResumeIdOrderByPosition(id).stream()
				.map(course -> course.copyFor(copy.getId()))
				.toList());
		return ResumeDetail.from(copy, experienceCopies, educationCopies, languageCopies, courseCopies);
	}

	@Transactional
	public void delete(UUID profileId, UUID id) {
		resumes.delete(findForProfile(profileId, id));
	}

	private ResumeDetail saveLists(Resume resume, ResumeRequest request) {
		UUID resumeId = resume.getId();
		List<Experience> savedExperiences = saveItems(experiences, experiences.findByResumeIdOrderByPosition(resumeId),
				request.experiences(), (data, position) -> new Experience(resumeId, data, position));
		List<Education> savedEducations = saveItems(educations, educations.findByResumeIdOrderByPosition(resumeId),
				request.educations(), (data, position) -> new Education(resumeId, data, position));
		List<Language> savedLanguages = saveItems(languages, languages.findByResumeIdOrderByPosition(resumeId),
				request.languages(), (data, position) -> new Language(resumeId, data, position));
		List<Course> savedCourses = saveItems(courses, courses.findByResumeIdOrderByPosition(resumeId),
				request.courses(), (data, position) -> new Course(resumeId, data, position));
		return ResumeDetail.from(resume, savedExperiences, savedEducations, savedLanguages, savedCourses);
	}

	private static <E extends ResumeItem<D>, D, R extends ItemRequest<D>> List<E> saveItems(
			JpaRepository<E, UUID> repository, List<E> current, List<R> sent, BiFunction<D, Integer, E> create) {
		Reconciliation<E, R> reconciliation = ListReconciliation.reconcile(current, ResumeItem::getId, sent,
				ItemRequest::id);
		repository.deleteAll(reconciliation.removed());
		List<E> saved = new ArrayList<>();
		for (ReconciledItem<E, R> item : reconciliation.items()) {
			int position = saved.size();
			if (item.saved() == null) {
				saved.add(create.apply(item.sent().data(), position));
			} else {
				item.saved().update(item.sent().data(), position);
				saved.add(item.saved());
			}
		}
		return repository.saveAll(saved);
	}

	private Resume findForProfile(UUID profileId, UUID id) {
		return resumes.findByIdAndProfileId(id, profileId).orElseThrow(ResourceNotFoundException::new);
	}
}
