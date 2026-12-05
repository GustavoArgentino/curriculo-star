package br.com.curriculostar.pdf.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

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
			.contexto { margin: 1mm 0; }
			ul { margin: 1mm 0 0 0; padding-left: 5mm; }
			li { margin-bottom: 0.8mm; }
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

	private static java.io.InputStream source(String file) {
		return PdfRenderer.class.getClassLoader().getResourceAsStream("liberation/" + file);
	}

	public static String html(ResumeDocument document) {
		StringBuilder html = new StringBuilder();
		html.append("<!DOCTYPE html><html lang=\"pt-BR\"><head><meta charset=\"UTF-8\"/><title>")
				.append(e(document.name())).append("</title><style>").append(STYLE).append("</style></head><body>");
		html.append("<h1>").append(e(document.name())).append("</h1>");
		html.append("<p class=\"contato\">").append(contact(document)).append("</p>");
		if (document.objective() != null) {
			html.append("<h2>Objetivo</h2><p>").append(e(document.objective())).append("</p>");
		}
		if (!document.experiences().isEmpty()) {
			html.append("<h2>Experiências</h2>");
			for (DocumentExperience experience : document.experiences()) {
				html.append("<div class=\"experiencia\"><p class=\"titulo\">").append(e(experience.title()))
						.append("</p><p class=\"subtitulo\">").append(e(experience.subtitle())).append("</p>");
				if (experience.context() != null) {
					html.append("<p class=\"contexto\">").append(e(experience.context())).append("</p>");
				}
				if (!experience.topics().isEmpty()) {
					html.append("<ul>");
					experience.topics().forEach(t -> html.append("<li>").append(e(t)).append("</li>"));
					html.append("</ul>");
				}
				html.append("</div>");
			}
		}
		if (document.education() != null) {
			html.append("<h2>Formação</h2><p>").append(e(document.education())).append("</p>");
		}
		if (!document.skills().isEmpty()) {
			html.append("<h2>Habilidades</h2><p>").append(e(String.join(" · ", document.skills())))
					.append("</p>");
		}
		return html.append("</body></html>").toString();
	}

	private static String contact(ResumeDocument document) {
		StringBuilder contact = new StringBuilder();
		split(contact, document.city() == null ? null : e(document.city()));
		split(contact, document.phone() == null ? null : e(document.phone()));
		if (document.email() != null) {
			split(contact, "<a href=\"mailto:" + e(document.email()) + "\">" + e(document.email()) + "</a>");
		}
		if (document.linkedin() != null) {
			String address = document.linkedin().startsWith("http") ? document.linkedin()
					: "https://" + document.linkedin();
			split(contact, "<a href=\"" + e(address) + "\">" + e(document.linkedin()) + "</a>");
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

	private static String e(String text) {
		return HtmlUtils.htmlEscape(text, "UTF-8");
	}
}
