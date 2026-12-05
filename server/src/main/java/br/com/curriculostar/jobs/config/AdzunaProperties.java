package br.com.curriculostar.jobs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "adzuna")
public record AdzunaProperties(String url, String appId, String appKey) {

	public boolean configured() {
		return appId != null && !appId.isBlank() && appKey != null && !appKey.isBlank();
	}
}
