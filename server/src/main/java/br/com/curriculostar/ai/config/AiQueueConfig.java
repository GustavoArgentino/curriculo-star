package br.com.curriculostar.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AiQueueConfig {

	@Bean
	public ThreadPoolTaskExecutor aiQueue() {
		ThreadPoolTaskExecutor queue = new ThreadPoolTaskExecutor();
		queue.setCorePoolSize(1);
		queue.setMaxPoolSize(1);
		queue.setThreadNamePrefix("ai-queue-");
		queue.setWaitForTasksToCompleteOnShutdown(false);
		queue.initialize();
		return queue;
	}
}
