package br.com.curriculostar.ai.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import br.com.curriculostar.ai.exception.AiFailureException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class OpenAiLanguageModelTest {

	private static final String COMPLETION = """
			{"id":"chatcmpl-1","object":"chat.completion","created":1,"model":"gpt-6-luna",
			"choices":[{"index":0,"message":{"role":"assistant","content":"{\\"ok\\": true}"},"finish_reason":"stop"}],
			"usage":{"prompt_tokens":1,"completion_tokens":1,"total_tokens":2}}
			""";

	private static final String ERROR = """
			{"error":{"message":"Incorrect API key provided: sk-test****","type":"invalid_request_error","code":"invalid_api_key"}}
			""";

	private final List<String> requests = new ArrayList<>();
	private HttpServer server;
	private int status;
	private String responseBody;
	private long delayMillis;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
		server.createContext("/v1/chat/completions", this::answer);
		server.start();
	}

	@AfterEach
	void stopServer() {
		server.stop(0);
	}

	@Test
	void returnsTheContentAndAsksForJsonWithoutReasoning() {
		respond(200, COMPLETION);

		String content = model("test-key").respondInJson("Responda em JSON.", "dados", 0.2);

		assertThat(content).isEqualTo("{\"ok\": true}");
		JsonNode request = JsonMapper.builder().build().readTree(requests.getFirst());
		assertThat(request.get("model").asString()).isEqualTo("gpt-6-luna");
		assertThat(request.get("reasoning_effort").asString()).isEqualTo("none");
		assertThat(request.get("temperature").asDouble()).isEqualTo(0.2);
		assertThat(request.get("response_format").get("type").asString()).isEqualTo("json_object");
	}

	@Test
	void anInvalidKeyMeansTheAiIsUnavailable() {
		respond(401, ERROR);

		assertUnavailable();
	}

	@Test
	void anExhaustedQuotaMeansTheAiIsUnavailable() {
		respond(429, ERROR);

		assertUnavailable();
	}

	@Test
	void aServerErrorMeansTheAiIsUnavailable() {
		respond(500, ERROR);

		assertUnavailable();
	}

	@Test
	void aSlowAnswerMeansTheAiTookTooLong() {
		respond(200, COMPLETION);
		delayMillis = 3000;

		assertThatThrownBy(() -> model("test-key").respondInJson("Responda em JSON.", "dados", 0.2))
				.isInstanceOf(AiFailureException.class)
				.hasMessage("A IA demorou demais para responder. Tente de novo em instantes.");
	}

	@Test
	void withoutAKeyTheAiIsNotConfiguredAndNothingIsCalled() {
		respond(200, COMPLETION);

		assertThatThrownBy(() -> model("").respondInJson("Responda em JSON.", "dados", 0.2))
				.isInstanceOf(AiFailureException.class)
				.hasMessage("A IA não está configurada neste servidor.");
		assertThat(requests).isEmpty();
	}

	@Test
	void theFailureNeverCarriesTheProviderErrorWithTheKey() {
		respond(401, ERROR);

		assertThatThrownBy(() -> model("test-key").respondInJson("Responda em JSON.", "dados", 0.2))
				.isInstanceOf(AiFailureException.class)
				.hasNoCause();
	}

	private void assertUnavailable() {
		assertThatThrownBy(() -> model("test-key").respondInJson("Responda em JSON.", "dados", 0.2))
				.isInstanceOf(AiFailureException.class)
				.hasMessage("A IA está indisponível no momento. Tente de novo mais tarde.");
	}

	private void respond(int status, String body) {
		this.status = status;
		this.responseBody = body;
	}

	private OpenAiLanguageModel model(String apiKey) {
		OpenAiChatModel chatModel = OpenAiChatModel.builder()
				.options(OpenAiChatOptions.builder()
						.baseUrl("http://localhost:" + server.getAddress().getPort() + "/v1")
						.apiKey(apiKey.isEmpty() ? "unused" : apiKey)
						.model("gpt-6-luna")
						.timeout(Duration.ofMillis(1000))
						.maxRetries(0)
						.build())
				.build();
		return new OpenAiLanguageModel(ChatClient.builder(chatModel), apiKey);
	}

	private void answer(HttpExchange exchange) throws IOException {
		requests.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
		try {
			Thread.sleep(delayMillis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		try {
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream body = exchange.getResponseBody()) {
				body.write(bytes);
			}
		} catch (IOException e) {
			exchange.close();
		}
	}
}
