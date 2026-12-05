package br.com.curriculostar.jobs;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AdzunaProperties.class)
public class JobsConfig {
}
