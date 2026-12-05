package br.com.curriculostar.pdf.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import br.com.curriculostar.pdf.dto.DocumentExperience;
import br.com.curriculostar.pdf.dto.Gap;
import br.com.curriculostar.pdf.dto.ResumeDocument;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.ResumeData;

@Component
public class DocumentBuilder {

	private static final Pattern GAP = Pattern.compile("\\[[^\\[\\]]+\\]");
	private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("pt-BR"));
	private static final String WHERE_IN_RESUME = "Currículo";

	public ResumeDocument build(ResumeData resume, List<ExperienceResponse> experiences) {
		return new ResumeDocument(
				resume.fullName().trim(),
				text(resume.city()),
				text(resume.email()),
				text(resume.phone()),
				text(resume.linkedin()),
				text(resume.objective()),
				experiences.stream().map(e -> experience(e.data())).toList(),
				text(resume.education()),
				resume.skills().stream().map(String::trim).filter(h -> !h.isEmpty()).toList());
	}

	public List<Gap> gaps(ResumeData resume, List<ExperienceResponse> experiences) {
		List<Gap> gaps = new ArrayList<>();
		fields(new Field("Título", resume.title()), new Field("Nome completo", resume.fullName()),
				new Field("Cidade", resume.city()), new Field("E-mail", resume.email()),
				new Field("Telefone", resume.phone()), new Field("LinkedIn", resume.linkedin()),
				new Field("Objetivo", resume.objective()), new Field("Formação", resume.education()),
				new Field("Habilidades", String.join(", ", resume.skills())))
				.forEach(field -> search(gaps, WHERE_IN_RESUME, null, field));
		for (ExperienceResponse experience : experiences) {
			ExperienceData data = experience.data();
			String where = title(data);
			fields(new Field("Organização", data.organization()), new Field("Cargo", data.role()),
					new Field("Situação", data.situation()), new Field("Tarefa", data.task()),
					new Field("Ação", data.action()), new Field("Resultado", data.result()))
					.forEach(field -> search(gaps, where, experience.id(), field));
		}
		return gaps;
	}

	private static DocumentExperience experience(ExperienceData data) {
		String context = joinSentences(text(data.situation()), text(data.task()));
		List<String> topics = Stream.of(text(data.action()), text(data.result()))
				.filter(t -> t != null)
				.toList();
		return new DocumentExperience(title(data), data.type().label() + " · " + period(data), context,
				topics);
	}

	private static String title(ExperienceData data) {
		String role = text(data.role());
		String organization = data.organization().trim();
		return role == null ? organization : role + " — " + organization;
	}

	private static String period(ExperienceData data) {
		return monthAndYear(data.startDate()) + " – " + (data.endDate() == null ? "atual" : monthAndYear(data.endDate()));
	}

	private static String monthAndYear(LocalDate data) {
		return data.format(MONTH).replace(".", "").toLowerCase(Locale.ROOT) + "/" + data.getYear();
	}

	private static String joinSentences(String first, String second) {
		if (first == null) {
			return second;
		}
		if (second == null) {
			return first;
		}
		return withPeriod(first) + " " + second;
	}

	private static String withPeriod(String sentence) {
		return sentence.matches(".*[.!?]$") ? sentence : sentence + ".";
	}

	private record Field(String label, String value) {
	}

	private static List<Field> fields(Field... fields) {
		return List.of(fields);
	}

	private static void search(List<Gap> gaps, String where, UUID experienceId,
			Field field) {
		if (field.value() == null) {
			return;
		}
		Matcher found = GAP.matcher(field.value());
		while (found.find()) {
			gaps.add(new Gap(where, experienceId, field.label(), found.group()));
		}
	}

	private static String text(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
