package br.com.curriculostar.auth.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties(SupabaseProperties.class)
public class SecurityConfig {

	private static final String BODY_401 = """
			{"type":"about:blank","title":"Não autenticado","status":401,\
			"detail":"Você precisa entrar novamente para continuar."}""";

	@Bean
	public SecurityFilterChain filters(HttpSecurity http) throws Exception {
		AuthenticationEntryPoint unauthenticated = (request, response, exception) -> {
			response.setStatus(HttpStatus.UNAUTHORIZED.value());
			response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.getWriter().write(BODY_401);
		};
		return http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(routes -> routes
						.requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
						.requestMatchers(HttpMethod.POST, "/auth/google").permitAll()
						.requestMatchers("/error").permitAll()
						.anyRequest().authenticated())
				.oauth2ResourceServer(server -> server
						.jwt(Customizer.withDefaults())
						.authenticationEntryPoint(unauthenticated))
				.exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(unauthenticated))
				.build();
	}

	@Bean
	public JwtDecoder jwtDecoder(SupabaseProperties supabase) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder
				.withJwkSetUri(supabase.urlAuth() + "/.well-known/jwks.json")
				.jwsAlgorithm(SignatureAlgorithm.ES256)
				.build();
		OAuth2TokenValidator<Jwt> validations = new DelegatingOAuth2TokenValidator<>(
				JwtValidators.createDefaultWithIssuer(supabase.urlAuth()),
				new JwtClaimValidator<List<String>>(JwtClaimNames.AUD, aud -> aud != null && aud.contains("authenticated")));
		decoder.setJwtValidator(validations);
		return decoder;
	}
}
