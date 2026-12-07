package br.com.curriculostar.jobs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jsearch")
public record JSearchProperties(String url, String apiKey) {

	public boolean configured() {
		return apiKey != null && !apiKey.isBlank();
	}
}
