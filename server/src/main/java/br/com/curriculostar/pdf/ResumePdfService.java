package br.com.curriculostar.pdf;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.curriculostar.resume.ExperienceResponse;
import br.com.curriculostar.resume.ExperienceService;
import br.com.curriculostar.resume.ResumeData;
import br.com.curriculostar.resume.ResumeService;

@Service
public class ResumePdfService {

	private final ResumeService resumes;
	private final ExperienceService experiences;
	private final DocumentBuilder builder;
	private final PdfRenderer renderer;

	public ResumePdfService(ResumeService resumes, ExperienceService experiences,
			DocumentBuilder builder, PdfRenderer renderer) {
		this.resumes = resumes;
		this.experiences = experiences;
		this.builder = builder;
		this.renderer = renderer;
	}

	public PdfFile generate(UUID profileId, UUID resumeId) {
		ResumeData resume = resumes.search(profileId, resumeId).data();
		List<ExperienceResponse> list = experiences.list(profileId, resumeId);
		List<Gap> gaps = builder.gaps(resume, list);
		if (!gaps.isEmpty()) {
			throw new ResumeGapsException(gaps);
		}
		byte[] content = renderer.render(builder.build(resume, list));
		return new PdfFile(fileName(resume), content);
	}

	private static String fileName(ResumeData resume) {
		String name = "Curriculo - " + resume.fullName().trim() + " - " + resume.title().trim();
		return name.replaceAll("[\\\\/:*?\"<>|]", "-") + ".pdf";
	}
}
