package br.com.curriculostar.ai.service;

import static br.com.curriculostar.ai.service.ResumeForAi.textOrEmpty;
import static br.com.curriculostar.ai.service.ResumeForAi.texts;
import static br.com.curriculostar.ai.service.ResumeForAi.truncate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.ai.client.LanguageModel;
import br.com.curriculostar.ai.dto.CompatibilityResponse;
import br.com.curriculostar.ai.dto.CompatibilityResult;
import br.com.curriculostar.ai.exception.AiFailureException;
import br.com.curriculostar.jobs.dto.JobResponse;
import br.com.curriculostar.resume.dto.ExperienceResponse;
import br.com.curriculostar.resume.dto.ResumeData;

@Component
public class CompatibilityAi {

	private static final Logger log = LoggerFactory.getLogger(CompatibilityAi.class);

	private static final double TEMPERATURE = 0.2;
	private static final int ATTEMPTS = 2;
	private static final int MAX_STRENGTHS = 3;
	private static final int MAX_GAPS = 5;
	private static final int MAX_DESCRIPTION = 3000;

	private final LanguageModel model;
	private final JsonMapper json;
	private final String instructions;

	public CompatibilityAi(LanguageModel model, JsonMapper json,
			@Value("classpath:prompts/compatibility.st") Resource prompt) {
		this.model = model;
		this.json = json;
		try {
			this.instructions = prompt.getContentAsString(StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public String compare(ResumeData resume, List<ExperienceResponse> experiences, JobResponse job) {
		String data = ResumeForAi.delimited(json, "user_resume",
				ResumeForAi.data(resume, ResumeForAi.mostRecent(experiences)))
				+ "\n" + ResumeForAi.delimited(json, "job", jobData(job));
		for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
			String response = model.respondInJson(instructions, data, TEMPERATURE);
			try {
				CompatibilityResponse read = json.readValue(response, CompatibilityResponse.class);
				if (read != null && read.valid()) {
					return json.writeValueAsString(new CompatibilityResult(read.score(),
							texts(read.strengths()).stream().limit(MAX_STRENGTHS).toList(),
							texts(read.gaps()).stream().limit(MAX_GAPS).toList()));
				}
				log.warn("Incomplete or out-of-range compatibility response on attempt {}", attempt);
			} catch (JacksonException e) {
				log.warn("Malformed compatibility response on attempt {}", attempt);
			}
		}
		throw new AiFailureException("A IA não respondeu no formato esperado. Tente de novo.", null);
	}

	private static Map<String, String> jobData(JobResponse job) {
		Map<String, String> data = new LinkedHashMap<>();
		data.put("title", truncate(job.title()));
		String description = textOrEmpty(job.description());
		data.put("description", description.length() > MAX_DESCRIPTION ? description.substring(0, MAX_DESCRIPTION) : description);
		return data;
	}
}
