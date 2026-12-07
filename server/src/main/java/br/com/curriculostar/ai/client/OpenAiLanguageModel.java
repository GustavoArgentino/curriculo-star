package br.com.curriculostar.ai.client;

import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.util.Objects;
import java.util.stream.Stream;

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
				log.warn("The AI call timed out: {}", summaryWithoutProviderMessage(e));
				throw new AiFailureException("A IA demorou demais para responder. Tente de novo em instantes.", null);
			}
			log.warn("The AI call failed: {}", summaryWithoutProviderMessage(e));
			throw new AiFailureException("A IA está indisponível no momento. Tente de novo mais tarde.", null);
		}
	}

	private static String summaryWithoutProviderMessage(Throwable error) {
		return causes(error)
				.filter(OpenAIServiceException.class::isInstance)
				.map(OpenAIServiceException.class::cast)
				.findFirst()
				.map(service -> "status " + service.statusCode() + " " + service.getClass().getSimpleName()
						+ " type=" + service.type().orElse("-") + " code=" + service.code().orElse("-"))
				.orElseGet(() -> causes(error).reduce((first, second) -> second).orElseThrow().getClass().getSimpleName());
	}

	private static boolean tookTooLong(Throwable error) {
		if (causes(error).anyMatch(ConnectException.class::isInstance)) {
			return false;
		}
		return causes(error).anyMatch(cause -> cause instanceof InterruptedIOException
				|| cause instanceof HttpTimeoutException);
	}

	private static Stream<Throwable> causes(Throwable error) {
		return Stream.iterate(error, Objects::nonNull, Throwable::getCause);
	}
}
