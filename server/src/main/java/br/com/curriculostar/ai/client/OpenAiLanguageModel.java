package br.com.curriculostar.ai.client;

import java.io.InterruptedIOException;
import java.net.http.HttpTimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel.ResponseFormat;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.openai.errors.OpenAIServiceException;

import br.com.curriculostar.ai.exception.AiFailureException;

@Component
public class OpenAiLanguageModel implements LanguageModel {

	private static final Logger log = LoggerFactory.getLogger(OpenAiLanguageModel.class);

	private final ChatClient chatClient;
	private final boolean configured;

	public OpenAiLanguageModel(ChatClient.Builder builder, @Value("${spring.ai.openai.api-key:}") String apiKey) {
		this.chatClient = builder.build();
		this.configured = !apiKey.isBlank();
	}

	@Override
	public String respondInJson(String instructions, String userData, double temperature) {
		if (!configured) {
			throw new AiFailureException("A IA não está configurada neste servidor.", null);
		}
		try {
			return chatClient.prompt()
					.system(instructions)
					.user(userData)
					.options(OpenAiChatOptions.builder()
							.temperature(temperature)
							.reasoningEffort("none")
							.responseFormat(ResponseFormat.builder().type(ResponseFormat.Type.JSON_OBJECT).build()))
					.call()
					.content();
		} catch (RuntimeException e) {
			if (tookTooLong(e)) {
				log.warn("The AI call timed out");
				throw new AiFailureException("A IA demorou demais para responder. Tente de novo em instantes.", null);
			}
			log.warn("The AI call failed: {}", describe(e));
			throw new AiFailureException("A IA está indisponível no momento. Tente de novo mais tarde.", null);
		}
	}

	private static String describe(Throwable error) {
		for (Throwable current = error; current != null; current = current.getCause()) {
			if (current instanceof OpenAIServiceException service) {
				return "status " + service.statusCode() + " (" + service.getClass().getSimpleName() + ")";
			}
		}
		Throwable root = error;
		while (root.getCause() != null) {
			root = root.getCause();
		}
		return root.getClass().getSimpleName();
	}

	private static boolean tookTooLong(Throwable error) {
		for (Throwable current = error; current != null; current = current.getCause()) {
			if (current instanceof InterruptedIOException || current instanceof HttpTimeoutException) {
				return true;
			}
		}
		return false;
	}
}
