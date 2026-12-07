package br.com.curriculostar.pdf.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import br.com.curriculostar.pdf.dto.DocumentCourse;
import br.com.curriculostar.pdf.dto.DocumentEducation;
import br.com.curriculostar.pdf.dto.DocumentExperience;
import br.com.curriculostar.pdf.dto.Gap;
import br.com.curriculostar.pdf.dto.ResumeDocument;
import br.com.curriculostar.resume.dto.CourseData;
import br.com.curriculostar.resume.dto.CourseResponse;
import br.com.curriculostar.resume.dto.EducationData;
import br.com.curriculostar.resume.dto.EducationResponse;
import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.LanguageData;
import br.com.curriculostar.resume.dto.LanguageResponse;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.dto.ResumeDetail;

@Component
public class DocumentBuilder {

	private static final Pattern GAP = Pattern.compile("\\[[^\\[\\]]+\\]");
	private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("pt-BR"));
	private static final String WHERE_IN_RESUME = "Currículo";

	public ResumeDocument build(ResumeDetail detail) {
		ResumeData resume = detail.data();
		return new ResumeDocument(
				resume.fullName().trim(),
				text(resume.city()),
				text(resume.email()),
				text(resume.phone()),
				text(resume.linkedin()),
				text(resume.objective()),
				detail.experiences().stream().map(e -> experience(e.data())).toList(),
				detail.educations().stream().map(e -> education(e.data())).toList(),
				detail.courses().stream().map(CourseResponse::data).map(DocumentBuilder::course).toList(),
				detail.languages().stream().map(LanguageResponse::data).map(DocumentBuilder::language).toList(),
				resume.skills().stream().map(String::trim).filter(h -> !h.isEmpty()).toList());
	}

	public List<Gap> gaps(ResumeDetail detail) {
		ResumeData resume = detail.data();
		List<Gap> gaps = new ArrayList<>();
		fields(new Field("Título", resume.title()), new Field("Nome completo", resume.fullName()),
				new Field("Cidade", resume.city()), new Field("E-mail", resume.email()),
				new Field("Telefone", resume.phone()), new Field("LinkedIn", resume.linkedin()),
				new Field("Objetivo", resume.objective()),
				new Field("Habilidades", String.join(", ", resume.skills())))
				.forEach(field -> search(gaps, WHERE_IN_RESUME, null, field));
		for (ExperienceResponse experience : detail.experiences()) {
			ExperienceData data = experience.data();
			String where = title(data);
			fields(new Field("Organização", data.organization()), new Field("Cargo", data.role()),
					new Field("O que você fazia", data.description()))
					.forEach(field -> search(gaps, where, experience.id(), field));
		}
		for (EducationResponse education : detail.educations()) {
			EducationData data = education.data();
			String where = title(data);
			fields(new Field("Instituição", data.institution()), new Field("Curso ou área", data.course()))
					.forEach(field -> search(gaps, where, education.id(), field));
		}
		for (CourseResponse course : detail.courses()) {
			CourseData data = course.data();
			String where = data.name().trim();
			fields(new Field("Nome do curso", data.name()), new Field("Instituição", data.institution()))
					.forEach(field -> search(gaps, where, course.id(), field));
		}
		for (LanguageResponse language : detail.languages()) {
			String name = language.data().name();
			search(gaps, name.trim(), language.id(), new Field("Idioma", name));
		}
		return gaps;
	}

	private static DocumentExperience experience(ExperienceData data) {
		List<String> paragraphs = data.description() == null ? List.of()
				: data.description().lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
		return new DocumentExperience(title(data), data.type().label() + " · " + period(data), paragraphs);
	}

	private static DocumentEducation education(EducationData data) {
		String period = period(data);
		return new DocumentEducation(title(data),
				period == null ? data.level().label() : data.level().label() + " · " + period);
	}

	private static DocumentCourse course(CourseData data) {
		List<String> details = new ArrayList<>();
		if (text(data.institution()) != null) {
			details.add(data.institution().trim());
		}
		if (data.year() != null) {
			details.add(String.valueOf(data.year()));
		}
		if (data.hours() != null) {
			details.add(data.hours() + " h");
		}
		return new DocumentCourse(data.name().trim(), details.isEmpty() ? null : String.join(" · ", details));
	}

	private static String language(LanguageData data) {
		return data.name().trim() + " — " + data.level().label();
	}

	private static String title(EducationData data) {
		return data.course().trim() + " — " + data.institution().trim();
	}

	private static String period(EducationData data) {
		if (data.startDate() == null && data.endDate() == null) {
			return null;
		}
		if (data.startDate() == null) {
			return "conclusão em " + monthAndYear(data.endDate());
		}
		if (data.endDate() == null) {
			return "desde " + monthAndYear(data.startDate());
		}
		return monthAndYear(data.startDate()) + " – " + monthAndYear(data.endDate());
	}

	public static String title(ExperienceData data) {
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

	private record Field(String label, String value) {
	}

	private static List<Field> fields(Field... fields) {
		return List.of(fields);
	}

	private static void search(List<Gap> gaps, String where, UUID cardId, Field field) {
		if (field.value() == null) {
			return;
		}
		Matcher found = GAP.matcher(field.value());
		while (found.find()) {
			gaps.add(new Gap(where, cardId, field.label(), found.group()));
		}
	}

	private static String text(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
