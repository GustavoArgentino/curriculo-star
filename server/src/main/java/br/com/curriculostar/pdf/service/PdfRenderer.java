package br.com.curriculostar.pdf.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import br.com.curriculostar.pdf.dto.DocumentCourse;
import br.com.curriculostar.pdf.dto.DocumentEducation;
import br.com.curriculostar.pdf.dto.DocumentExperience;
import br.com.curriculostar.pdf.dto.ResumeDocument;

@Component
public class PdfRenderer {

	private static final String SOURCE = "Liberation Sans";

	private static final String STYLE = """
			@page { size: A4; margin: 18mm 18mm 16mm 18mm; }
			body { font-family: 'Liberation Sans'; font-size: 10.5pt; color: #1f2328; line-height: 1.4; }
			h1 { font-size: 20pt; margin: 0 0 2mm 0; }
			.contato { color: #444; font-size: 9.5pt; margin-bottom: 5mm; }
			.contato a { color: #1a4f9c; text-decoration: none; }
			h2 { font-size: 11pt; text-transform: uppercase; letter-spacing: 0.5pt; color: #1a4f9c;
				border-bottom: 0.8pt solid #1a4f9c; padding-bottom: 1mm; margin: 6mm 0 2.5mm 0; }
			.experiencia { margin-bottom: 4mm; page-break-inside: avoid; }
			.titulo { font-weight: bold; }
			.subtitulo { color: #555; font-size: 9.5pt; margin-bottom: 1mm; }
			.descricao { margin: 1mm 0; }
			p { margin: 0; }
			""";

	public byte[] render(ResumeDocument document) {
		try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
			PdfRendererBuilder builder = new PdfRendererBuilder();
			builder.useFastMode();
			builder.useFont(() -> source("LiberationSans-Regular.ttf"), SOURCE, 400, FontStyle.NORMAL, true);
			builder.useFont(() -> source("LiberationSans-Bold.ttf"), SOURCE, 700, FontStyle.NORMAL, true);
			builder.useFont(() -> source("LiberationSans-Italic.ttf"), SOURCE, 400, FontStyle.ITALIC, true);
			builder.withHtmlContent(html(document), null);
			builder.toStream(output);
			builder.run();
			return output.toByteArray();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static InputStream source(String file) {
		return PdfRenderer.class.getClassLoader().getResourceAsStream("liberation/" + file);
	}

	public static String html(ResumeDocument document) {
		StringBuilder html = new StringBuilder();
		html.append("<!DOCTYPE html><html lang=\"pt-BR\"><head><meta charset=\"UTF-8\"/><title>")
				.append(escape(document.name())).append("</title><style>").append(STYLE).append("</style></head><body>");
		html.append("<h1>").append(escape(document.name())).append("</h1>");
		String contact = contact(document);
		if (!contact.isEmpty()) {
			html.append("<p class=\"contato\">").append(contact).append("</p>");
		}
		if (document.objective() != null) {
			html.append("<h2>Objetivo</h2><p>").append(escape(document.objective())).append("</p>");
		}
		if (!document.experiences().isEmpty()) {
			html.append("<h2>Experiências</h2>");
			for (DocumentExperience experience : document.experiences()) {
				html.append("<div class=\"experiencia\"><p class=\"titulo\">").append(escape(experience.title()))
						.append("</p><p class=\"subtitulo\">").append(escape(experience.subtitle())).append("</p>");
				experience.paragraphs().forEach(
						p -> html.append("<p class=\"descricao\">").append(escape(p)).append("</p>"));
				html.append("</div>");
			}
		}
		if (!document.educations().isEmpty()) {
			html.append("<h2>Formação</h2>");
			for (DocumentEducation education : document.educations()) {
				html.append("<div class=\"experiencia\"><p class=\"titulo\">").append(escape(education.title()))
						.append("</p><p class=\"subtitulo\">").append(escape(education.subtitle())).append("</p></div>");
			}
		}
		if (!document.courses().isEmpty()) {
			html.append("<h2>Cursos e certificados</h2>");
			for (DocumentCourse course : document.courses()) {
				html.append("<div class=\"experiencia\"><p class=\"titulo\">").append(escape(course.title())).append("</p>");
				if (course.subtitle() != null) {
					html.append("<p class=\"subtitulo\">").append(escape(course.subtitle())).append("</p>");
				}
				html.append("</div>");
			}
		}
		if (!document.languages().isEmpty()) {
			html.append("<h2>Idiomas</h2><p>").append(escape(String.join(" · ", document.languages()))).append("</p>");
		}
		if (!document.skills().isEmpty()) {
			html.append("<h2>Habilidades</h2><p>").append(escape(String.join(" · ", document.skills())))
					.append("</p>");
		}
		return html.append("</body></html>").toString();
	}

	private static String contact(ResumeDocument document) {
		StringBuilder contact = new StringBuilder();
		split(contact, document.city() == null ? null : escape(document.city()));
		split(contact, document.phone() == null ? null : escape(document.phone()));
		if (document.email() != null) {
			split(contact, "<a href=\"mailto:" + escape(document.email()) + "\">" + escape(document.email()) + "</a>");
		}
		if (document.linkedin() != null) {
			String address = document.linkedin().startsWith("http") ? document.linkedin()
					: "https://" + document.linkedin();
			split(contact, "<a href=\"" + escape(address) + "\">" + escape(document.linkedin()) + "</a>");
		}
		return contact.toString();
	}

	private static void split(StringBuilder destination, String excerpt) {
		if (excerpt == null) {
			return;
		}
		if (!destination.isEmpty()) {
			destination.append(" · ");
		}
		destination.append(excerpt);
	}

	private static String escape(String text) {
		return HtmlUtils.htmlEscape(text, "UTF-8");
	}
}
