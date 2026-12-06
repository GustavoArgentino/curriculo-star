package br.com.curriculostar.ai.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import tools.jackson.databind.json.JsonMapper;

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

public final class ResumeForAi {

	public static final int MAX_EXPERIENCES = 10;
	public static final String ID_PREFIX = "e";
	private static final int TEXT_LIMIT = 400;
	private static final Comparator<ExperienceResponse> MOST_RECENT_FIRST = Comparator
			.comparing((ExperienceResponse e) -> Objects.requireNonNullElse(e.data().endDate(), LocalDate.MAX))
			.thenComparing(e -> e.data().startDate())
			.reversed();

	private ResumeForAi() {
	}

	public static List<ExperienceResponse> mostRecent(List<ExperienceResponse> experiences) {
		return experiences.stream()
				.sorted(MOST_RECENT_FIRST)
				.limit(MAX_EXPERIENCES)
				.toList();
	}

	public static Map<String, Object> data(ResumeDetail detail, List<ExperienceResponse> recent) {
		ResumeData resume = detail.data();
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("title", resume.title());
		data.put("objective", textOrEmpty(resume.objective()));
		data.put("educations", detail.educations().stream().map(EducationResponse::data).map(ResumeForAi::education)
				.toList());
		data.put("courses", detail.courses().stream().map(CourseResponse::data).map(ResumeForAi::course).toList());
		data.put("languages", detail.languages().stream().map(LanguageResponse::data).map(ResumeForAi::language)
				.toList());
		data.put("skills", resume.skills());
		data.put("city", textOrEmpty(resume.city()));
		data.put("phone_provided", filled(resume.phone()));
		data.put("linkedin_provided", filled(resume.linkedin()));
		data.put("no_formal_experience", resume.noFormalExperience());
		List<Map<String, String>> experiences = new ArrayList<>();
		for (int i = 0; i < recent.size(); i++) {
			experiences.add(experience(ID_PREFIX + (i + 1), recent.get(i).data()));
		}
		data.put("experiences", experiences);
		return data;
	}

	public static String delimited(JsonMapper json, String markup, Object data) {
		String escaped = json.writeValueAsString(data).replace("<", "\\u003c").replace(">", "\\u003e");
		return "<" + markup + ">\n" + escaped + "\n</" + markup + ">";
	}

	public static List<String> texts(List<String> list) {
		return list == null ? List.of()
				: list.stream().filter(ResumeForAi::filled).map(ResumeForAi::truncate).toList();
	}

	public static String truncate(String text) {
		return truncate(text, TEXT_LIMIT);
	}

	public static String truncate(String text, int limit) {
		String clean = text.strip();
		return clean.codePointCount(0, clean.length()) <= limit
				? clean
				: clean.substring(0, clean.offsetByCodePoints(0, limit)).strip();
	}

	public static boolean filled(String text) {
		return text != null && !text.isBlank();
	}

	public static String textOrEmpty(String text) {
		return text == null ? "" : text;
	}

	private static Map<String, String> education(EducationData data) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("level", data.level().name());
		fields.put("course", data.course());
		fields.put("institution", data.institution());
		fields.put("start", data.startDate() == null ? "" : data.startDate().toString());
		fields.put("end", data.endDate() == null ? "" : data.endDate().toString());
		return fields;
	}

	private static Map<String, String> course(CourseData data) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("name", data.name());
		fields.put("institution", textOrEmpty(data.institution()));
		fields.put("year", data.year() == null ? "" : data.year().toString());
		fields.put("hours", data.hours() == null ? "" : data.hours().toString());
		return fields;
	}

	private static Map<String, String> language(LanguageData data) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("name", data.name());
		fields.put("level", data.level().name());
		return fields;
	}

	private static Map<String, String> experience(String id, ExperienceData data) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("id", id);
		fields.put("type", data.type().name());
		fields.put("organization", data.organization());
		fields.put("role", textOrEmpty(data.role()));
		fields.put("start", data.startDate().toString());
		fields.put("end", data.endDate() == null ? "atual" : data.endDate().toString());
		fields.put("description", textOrEmpty(data.description()));
		return fields;
	}
}
