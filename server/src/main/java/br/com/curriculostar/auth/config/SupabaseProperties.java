package br.com.curriculostar.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "supabase")
public record SupabaseProperties(String url, String publicKey) {

	public String urlAuth() {
		return url + "/auth/v1";
	}
}
