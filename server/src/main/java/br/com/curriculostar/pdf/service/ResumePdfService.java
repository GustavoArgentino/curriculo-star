package br.com.curriculostar.pdf.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.curriculostar.pdf.dto.Gap;
import br.com.curriculostar.pdf.dto.PdfFile;
import br.com.curriculostar.pdf.exception.ResumeGapsException;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.dto.ResumeDetail;
import br.com.curriculostar.resume.service.ResumeService;

@Service
public class ResumePdfService {

	private final ResumeService resumes;
	private final DocumentBuilder builder;
	private final PdfRenderer renderer;

	public ResumePdfService(ResumeService resumes, DocumentBuilder builder, PdfRenderer renderer) {
		this.resumes = resumes;
		this.builder = builder;
		this.renderer = renderer;
	}

	public PdfFile generate(UUID profileId, UUID resumeId) {
		ResumeDetail detail = resumes.search(profileId, resumeId);
		List<Gap> gaps = builder.gaps(detail);
		if (!gaps.isEmpty()) {
			throw new ResumeGapsException(gaps);
		}
		byte[] content = renderer.render(builder.build(detail));
		return new PdfFile(fileName(detail.data()), content);
	}

	private static String fileName(ResumeData resume) {
		String name = "Curriculo - " + resume.fullName().trim() + " - " + resume.title().trim();
		return name.replaceAll("[\\\\/:*?\"<>|]", "-") + ".pdf";
	}
}
