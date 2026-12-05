package br.com.curriculostar.jobs;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "adzuna")
public record AdzunaProperties(String url, String appId, String appKey) {

	boolean configured() {
		return appId != null && !appId.isBlank() && appKey != null && !appKey.isBlank();
	}
}
