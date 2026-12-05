package br.com.curriculostar.jobs.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.jobs.dto.ExternalJob;

class AdzunaConverterTest {

	private final JsonMapper json = JsonMapper.builder().build();

	private List<ExternalJob> converter(String response) {
		return AdzunaConverter.converter(json.readValue(response, AdzunaConverter.Response.class));
	}

	@Test
	void convertsACompleteResultStrippingHtml() {
		List<ExternalJob> jobs = converter("""
				{"count":1,"results":[{"id":"4521","title":"Estágio em <strong>Desenvolvimento</strong>",
				"company":{"display_name":"Empresa X"},"location":{"display_name":"Campinas, São Paulo"},
				"salary_min":1500,"salary_max":2000.5,
				"description":"Vaga para estudante de TI &amp; Kotlin\\n\\nàs tardes…",
				"redirect_url":"https://www.adzuna.com.br/land/ad/4521","created":"2026-11-30T12:00:00Z"}]}
				""");

		assertThat(jobs).containsExactly(new ExternalJob("ADZUNA", "4521", "Estágio em Desenvolvimento",
				"Empresa X", "Campinas, São Paulo", new BigDecimal("1500"), new BigDecimal("2000.5"),
				"Vaga para estudante de TI & Kotlin às tardes…", "https://www.adzuna.com.br/land/ad/4521",
				Instant.parse("2026-11-30T12:00:00Z")));
	}

	@Test
	void missingOptionalFieldsBecomeNull() {
		List<ExternalJob> jobs = converter("""
				{"results":[{"id":"7","title":"Auxiliar","redirect_url":"https://a/7","created":"data ruim"}]}
				""");

		assertThat(jobs).containsExactly(new ExternalJob("ADZUNA", "7", "Auxiliar", null, null, null, null, null,
				"https://a/7", null));
	}

	@Test
	void ignoresResultsWithoutIdTitleOrUrl() {
		List<ExternalJob> jobs = converter("""
				{"results":[{"title":"Sem id","redirect_url":"https://a"},{"id":"2","redirect_url":"https://b"},
				{"id":"3","title":"Sem endereço"},{"id":"4","title":"Ok","redirect_url":"https://d"}]}
				""");

		assertThat(jobs).extracting(ExternalJob::externalId).containsExactly("4");
	}

	@Test
	void responseWithoutResultsBecomesEmptyList() {
		assertThat(converter("{\"count\":0}")).isEmpty();
	}
}
