package br.com.curriculostar.core.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ErrorHandling extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ErrorHandling.class);

	private record ErrorMessage(String title, String detail) {
	}

	private static final ErrorMessage DEFAULT_CLIENT_MESSAGE =
			new ErrorMessage("Requisição inválida", "Não foi possível processar a requisição.");

	private static final ErrorMessage DEFAULT_SERVER_MESSAGE =
			new ErrorMessage("Erro no servidor", "Ocorreu um erro inesperado no servidor.");

	private static final Map<HttpStatus, ErrorMessage> MESSAGES = Map.of(
			HttpStatus.NOT_FOUND, new ErrorMessage("Não encontrado", "O recurso não foi encontrado."),
			HttpStatus.METHOD_NOT_ALLOWED, new ErrorMessage("Operação não permitida", "Operação não permitida."));

	@ExceptionHandler(Exception.class)
	public ProblemDetail unexpectedError(Exception e) {
		log.error("Unexpected error", e);
		return inPortuguese(ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR), null);
	}

	@Override
	protected ResponseEntity<Object> createResponseEntity(@Nullable Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		if (body instanceof ProblemDetail problem) {
			inPortuguese(problem, null);
		}
		return super.createResponseEntity(body, headers, status, request);
	}

	private static ProblemDetail inPortuguese(ProblemDetail problem, @Nullable String specificDetail) {
		HttpStatus status = HttpStatus.resolve(problem.getStatus());
		ErrorMessage fallback = status != null && status.is4xxClientError()
				? DEFAULT_CLIENT_MESSAGE
				: DEFAULT_SERVER_MESSAGE;
		ErrorMessage message = status == null ? fallback : MESSAGES.getOrDefault(status, fallback);
		problem.setTitle(message.title());
		problem.setDetail(specificDetail != null ? specificDetail : message.detail());
		return problem;
	}
}
