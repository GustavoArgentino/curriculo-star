package br.com.curriculostar.ai.client;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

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
			if (tookTooLong(e)) {
				throw new AiFailureException("A IA demorou demais para responder. Tente de novo em instantes.", e);
			}
			throw new AiFailureException("A IA local não está respondendo. Verifique se o Ollama está aberto.", e);
		}
	}

	private static boolean tookTooLong(Throwable error) {
		for (Throwable current = error; current != null; current = current.getCause()) {
			if (current instanceof SocketTimeoutException || current instanceof HttpTimeoutException) {
				return true;
			}
		}
		return false;
	}
}
