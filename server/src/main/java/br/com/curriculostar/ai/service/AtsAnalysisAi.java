package br.com.curriculostar.ai.service;

import static br.com.curriculostar.ai.service.ResumeForAi.ID_PREFIX;
import static br.com.curriculostar.ai.service.ResumeForAi.texts;
import static br.com.curriculostar.ai.service.ResumeForAi.truncate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.ai.client.LanguageModel;
import br.com.curriculostar.ai.dto.AtsResponse;
import br.com.curriculostar.ai.dto.AtsResult;
import br.com.curriculostar.ai.exception.AiFailureException;
import br.com.curriculostar.pdf.dto.Gap;
import br.com.curriculostar.pdf.service.DocumentBuilder;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.ResumeDetail;

@Component
public class AtsAnalysisAi {

	private static final Logger log = LoggerFactory.getLogger(AtsAnalysisAi.class);

	private static final double TEMPERATURE = 0.2;
	private static final int ATTEMPTS = 2;
	private static final int MAX_STRENGTHS = 3;
	private static final int MAX_ALERTS = 5;
	private static final int MAX_ADJUSTMENTS = 5;
	private static final int MAX_GAPS_IN_ALERT = 3;
	private static final List<String> MISSING_EXPERIENCE_WORDS = List.of("experiencia", "estagio");
	private static final String NO_FORMAL_EXPERIENCE = "Sem experiência formal ainda";

	private final LanguageModel model;
	private final JsonMapper json;
	private final DocumentBuilder builder;
	private final String instructions;

	public AtsAnalysisAi(LanguageModel model, JsonMapper json, DocumentBuilder builder,
			@Value("classpath:prompts/ats-analysis.st") Resource prompt) {
		this.model = model;
		this.json = json;
		this.builder = builder;
		try {
			this.instructions = prompt.getContentAsString(StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public String analyze(ResumeDetail resume) {
		List<ExperienceResponse> recent = ResumeForAi.mostRecent(resume.experiences());
		String data = ResumeForAi.delimited(json, "user_resume",
				ResumeForAi.data(resume, recent));
		for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
			String response = model.respondInJson(instructions, data, TEMPERATURE);
			try {
				AtsResponse read = json.readValue(response, AtsResponse.class);
				if (read != null && read.valid()) {
					return json.writeValueAsString(result(read, resume, recent));
				}
				log.warn("Incomplete or out-of-range ATS analysis response on attempt {}", attempt);
			} catch (JacksonException e) {
				log.warn("Malformed ATS analysis response on attempt {}", attempt);
			}
		}
		throw new AiFailureException("A IA não respondeu no formato esperado. Tente de novo.", null);
	}

	private AtsResult result(AtsResponse response, ResumeDetail resume, List<ExperienceResponse> recent) {
		boolean noFormalExperience = resume.data().noFormalExperience();
		List<String> alerts = new ArrayList<>(automaticAlerts(resume));
		texts(response.alerts()).stream()
				.filter(alert -> !noFormalExperience || !mentionsExperience(alert))
				.limit(Math.max(0, MAX_ALERTS - alerts.size()))
				.forEach(alerts::add);
		List<AtsResponse.Adjustment> adjustments = response.adjustments().stream()
				.filter(adjustment -> !noFormalExperience || !isAboutExperiences(adjustment))
				.map(adjustment -> new AtsResponse.Adjustment(truncate(adjustment.target()), truncate(adjustment.text())))
				.limit(MAX_ADJUSTMENTS)
				.toList();
		AtsResponse.Extracted extracted = new AtsResponse.Extracted(truncate(response.extracted().targetRole()),
				texts(response.extracted().skills()),
				noFormalExperience ? NO_FORMAL_EXPERIENCE : truncate(response.extracted().experienceDuration()));
		return new AtsResult(
				ScoreCalculation.calculate(response.criteria(), resume.data(), resume.experiences().size(),
						resume.educations().size()),
				response.criteria(),
				extracted,
				texts(response.strengths()).stream().limit(MAX_STRENGTHS).toList(),
				alerts,
				adjustments,
				comments(response.byExperience(), recent));
	}

	private static boolean mentionsExperience(String text) {
		if (text == null) {
			return false;
		}
		String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
		return MISSING_EXPERIENCE_WORDS.stream().anyMatch(plain::contains);
	}

	private static boolean isAboutExperiences(AtsResponse.Adjustment adjustment) {
		return mentionsExperience(adjustment.target());
	}

	private List<String> automaticAlerts(ResumeDetail resume) {
		List<String> alerts = new ArrayList<>();
		List<Gap> gaps = builder.gaps(resume);
		if (!gaps.isEmpty()) {
			String amount = gaps.size() == 1 ? "1 lacuna" : gaps.size() + " lacunas";
			String where = gaps.stream()
					.map(gap -> gap.where() + " → " + gap.field())
					.distinct()
					.limit(MAX_GAPS_IN_ALERT)
					.collect(Collectors.joining("; "));
			String remaining = gaps.size() > MAX_GAPS_IN_ALERT ? "; e outras" : "";
			alerts.add("Há " + amount + " [entre colchetes] para completar: " + where + remaining + ".");
		}
		if (resume.experiences().isEmpty() && !resume.data().noFormalExperience()) {
			alerts.add("Nenhuma experiência cadastrada: inclua estágios, projetos acadêmicos, cursos ou voluntariado.");
		}
		return alerts;
	}

	private static List<AtsResult.ExperienceComment> comments(List<AtsResponse.AiComment> fromAi,
			List<ExperienceResponse> recent) {
		Map<String, ExperienceResponse> byId = new LinkedHashMap<>();
		for (int i = 0; i < recent.size(); i++) {
			byId.put(ID_PREFIX + (i + 1), recent.get(i));
		}
		Map<UUID, AtsResult.ExperienceComment> comments = new LinkedHashMap<>();
		fromAi.stream()
				.filter(c -> byId.containsKey(c.experience()))
				.forEach(c -> {
					ExperienceResponse experience = byId.get(c.experience());
					comments.putIfAbsent(experience.id(), new AtsResult.ExperienceComment(
							experience.id(), DocumentBuilder.title(experience.data()), truncate(c.comment())));
				});
		return List.copyOf(comments.values());
	}
}
