package br.com.curriculostar.jobs.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import br.com.curriculostar.jobs.dto.ExternalJob;

class JSearchConverterTest {

	private final JsonMapper json = JsonMapper.builder().build();

	private List<ExternalJob> convert(String response) {
		return JSearchConverter.convert(json.readValue(response, JSearchConverter.Response.class));
	}

	@Test
	void convertsACompleteJobKeepingTheFullDescription() {
		List<ExternalJob> jobs = convert("""
				{"status":"OK","data":{"jobs":[{"job_id":"d3lY:token-da-busca","job_uid":"wyXKplS_F3aQWffeAAAAAA==",
				"job_title":" Desenvolvedor Backend Java ","employer_name":"Empresa X","job_location":"Campinas, SP",
				"job_city":"Campinas","job_min_salary":3000,"job_max_salary":4500.5,"job_salary_period":"MONTH",
				"job_description":"Sobre nós\\n\\nVaga para Java e Spring.","job_apply_link":"https://vagas.com/1",
				"job_google_link":"https://google.com/1","job_posted_at_datetime_utc":"2026-12-01T00:00:00.000Z"}],
				"cursor":"abc"}}
				""");

		assertThat(jobs).containsExactly(new ExternalJob("JSEARCH", "wyXKplS_F3aQWffeAAAAAA==",
				"Desenvolvedor Backend Java", "Empresa X", "Campinas, SP", new BigDecimal("3000"),
				new BigDecimal("4500.5"), "Sobre nós\n\nVaga para Java e Spring.", "https://vagas.com/1",
				Instant.parse("2026-12-01T00:00:00Z")));
	}

	@Test
	void missingOptionalFieldsBecomeNullAndTheListingLinkReplacesTheApplyLink() {
		List<ExternalJob> jobs = convert("""
				{"data":{"jobs":[{"job_uid":"7","job_title":"Auxiliar","job_google_link":"https://google.com/7",
				"job_posted_at_datetime_utc":"data ruim"}]}}
				""");

		assertThat(jobs).containsExactly(new ExternalJob("JSEARCH", "7", "Auxiliar", null, null, null, null, null,
				"https://google.com/7", null));
	}

	@Test
	void aSalaryThatIsNotMonthlyIsLeftOut() {
		List<ExternalJob> jobs = convert("""
				{"data":{"jobs":[{"job_uid":"9","job_title":"Analista","job_apply_link":"https://a/9",
				"job_min_salary":60000,"job_max_salary":80000,"job_salary_period":"YEAR"}]}}
				""");

		assertThat(jobs).extracting(ExternalJob::minSalary, ExternalJob::maxSalary)
				.containsExactly(tuple(null, null));
	}

	@Test
	void theCityIsUsedWhenThereIsNoLocation() {
		List<ExternalJob> jobs = convert("""
				{"data":{"jobs":[{"job_uid":"8","job_title":"Caixa","job_city":"Hortolândia",
				"job_apply_link":"https://a/8"}]}}
				""");

		assertThat(jobs).extracting(ExternalJob::city).containsExactly("Hortolândia");
	}

	@Test
	void ignoresJobsWithoutIdTitleOrLink() {
		List<ExternalJob> jobs = convert("""
				{"data":{"jobs":[{"job_title":"Sem id","job_apply_link":"https://a"},
				{"job_uid":"2","job_apply_link":"https://b"},{"job_uid":"3","job_title":"Sem link"},
				{"job_uid":"4","job_title":"Ok","job_apply_link":"https://d"}]}}
				""");

		assertThat(jobs).extracting(ExternalJob::externalId).containsExactly("4");
	}

	@Test
	void responseWithoutJobsBecomesEmptyList() {
		assertThat(convert("{\"status\":\"OK\"}")).isEmpty();
		assertThat(convert("{\"data\":{}}")).isEmpty();
	}
}
