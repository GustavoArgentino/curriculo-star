package br.com.curriculostar.jobs.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JSearchProperties.class)
public class JobsConfig {
}
