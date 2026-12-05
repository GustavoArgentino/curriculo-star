package br.com.curriculostar.pdf.controller;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import br.com.curriculostar.core.exception.ErrorHandling;
import br.com.curriculostar.pdf.dto.PdfFile;
import br.com.curriculostar.pdf.exception.ResumeGapsException;
import br.com.curriculostar.pdf.service.ResumePdfService;

@RestController
public class ResumePdfController {

	private final ResumePdfService pdfs;

	public ResumePdfController(ResumePdfService pdfs) {
		this.pdfs = pdfs;
	}

	@GetMapping("/resumes/{id}/pdf")
	public ResponseEntity<byte[]> generate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		PdfFile file = pdfs.generate(UUID.fromString(jwt.getSubject()), id);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename(file.name(), StandardCharsets.UTF_8).build()
								.toString())
				.body(file.content());
	}

	@ExceptionHandler(ResumeGapsException.class)
	public ResponseEntity<ProblemDetail> gaps(ResumeGapsException e) {
		ProblemDetail problem = ErrorHandling
				.inPortuguese(ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_CONTENT), e.getMessage());
		problem.setProperty("gaps", e.gaps());
		return ResponseEntity.unprocessableContent().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
	}
}
