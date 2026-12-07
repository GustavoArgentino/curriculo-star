package br.com.curriculostar.jobs.client;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import br.com.curriculostar.jobs.config.JSearchProperties;
import br.com.curriculostar.jobs.dto.ExternalJob;
import br.com.curriculostar.jobs.exception.JobSourceUnavailableException;

@Component
public class JSearchJobSource implements JobSource {

	private static final Logger log = LoggerFactory.getLogger(JSearchJobSource.class);
	private static final String NOT_RESPONDING = "A busca de vagas não está respondendo.";
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
	private static final Duration READ_TIMEOUT = Duration.ofSeconds(20);

	private final JSearchProperties jsearch;
	private final RestClient restClient;

	public JSearchJobSource(JSearchProperties jsearch) {
		this.jsearch = jsearch;
		SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
		requests.setConnectTimeout(CONNECT_TIMEOUT);
		requests.setReadTimeout(READ_TIMEOUT);
		this.restClient = RestClient.builder()
				.baseUrl(jsearch.url())
				.defaultHeader("X-RapidAPI-Key", jsearch.apiKey())
				.defaultHeader("X-RapidAPI-Host", URI.create(jsearch.url()).getHost())
				.requestFactory(requests)
				.build();
	}

	@Override
	public List<ExternalJob> search(String query) {
		if (!jsearch.configured()) {
			throw new JobSourceUnavailableException("A busca de vagas não está configurada no servidor.");
		}
		try {
			JSearchConverter.Response response = restClient.get()
					.uri(uri -> uri.path("/search-v2")
							.queryParam("query", query)
							.queryParam("page", 1)
							.queryParam("num_pages", 1)
							.queryParam("country", "br")
							.queryParam("date_posted", "month")
							.build())
					.retrieve()
					.body(JSearchConverter.Response.class);
			return JSearchConverter.converter(response);
		} catch (RestClientResponseException e) {
			log.warn("JSearch responded with status {}", e.getStatusCode().value());
			throw new JobSourceUnavailableException(NOT_RESPONDING);
		} catch (RestClientException e) {
			log.warn("JSearch did not respond: {}", e.getClass().getSimpleName());
			throw new JobSourceUnavailableException(NOT_RESPONDING);
		}
	}
}
