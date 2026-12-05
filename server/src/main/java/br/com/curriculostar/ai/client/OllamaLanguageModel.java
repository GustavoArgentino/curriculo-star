package br.com.curriculostar.ai.client;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Component;

import br.com.curriculostar.ai.exception.AiFailureException;

@Component
public class OllamaLanguageModel implements LanguageModel {

	private final ChatClient chatClient;

	public OllamaLanguageModel(ChatClient.Builder builder) {
		this.chatClient = builder.build();
	}

	@Override
	public String respondInJson(String instructions, String userData, double temperature) {
		try {
			return chatClient.prompt()
					.system(instructions)
					.user(userData)
					.options(OllamaChatOptions.builder()
							.temperature(temperature)
							.format("json")
							.disableThinking())
					.call()
					.content();
		} catch (RuntimeException e) {
			throw new AiFailureException("A IA local não está respondendo. Verifique se o Ollama está aberto.", e);
		}
	}
}
