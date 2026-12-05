package br.com.curriculostar.jobs.client;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import br.com.curriculostar.jobs.config.AdzunaProperties;
import br.com.curriculostar.jobs.dto.ExternalJob;
import br.com.curriculostar.jobs.exception.JobSourceUnavailableException;

@Component
public class AdzunaJobSource implements JobSource {

	private static final Logger log = LoggerFactory.getLogger(AdzunaJobSource.class);
	private static final String NOT_RESPONDING = "A busca de vagas não está respondendo.";
	private static final int RESULTS = 20;
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
	private static final Duration READ_TIMEOUT = Duration.ofSeconds(15);

	private final AdzunaProperties adzuna;
	private final RestClient restClient;

	public AdzunaJobSource(AdzunaProperties adzuna) {
		this.adzuna = adzuna;
		SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
		requests.setConnectTimeout(CONNECT_TIMEOUT);
		requests.setReadTimeout(READ_TIMEOUT);
		this.restClient = RestClient.builder().baseUrl(adzuna.url()).requestFactory(requests).build();
	}

	@Override
	public List<ExternalJob> search(String keyword, String city) {
		if (!adzuna.configured()) {
			throw new JobSourceUnavailableException("A busca de vagas não está configurada no servidor.");
		}
		try {
			AdzunaConverter.Response response = restClient.get()
					.uri(uri -> uri.path("/jobs/br/search/1")
							.queryParam("app_id", adzuna.appId())
							.queryParam("app_key", adzuna.appKey())
							.queryParam("results_per_page", RESULTS)
							.queryParam("sort_by", "date")
							.queryParamIfPresent("what", optionalText(keyword))
							.queryParamIfPresent("where", optionalText(city))
							.build())
					.retrieve()
					.body(AdzunaConverter.Response.class);
			return AdzunaConverter.converter(response);
		} catch (RestClientResponseException e) {
			log.warn("Adzuna responded with status {}", e.getStatusCode().value());
			throw new JobSourceUnavailableException(NOT_RESPONDING);
		} catch (RestClientException e) {
			log.warn("Adzuna did not respond: {}", e.getClass().getSimpleName());
			throw new JobSourceUnavailableException(NOT_RESPONDING);
		}
	}

	private static Optional<String> optionalText(String text) {
		return text == null || text.isBlank() ? Optional.empty() : Optional.of(text.strip());
	}
}
