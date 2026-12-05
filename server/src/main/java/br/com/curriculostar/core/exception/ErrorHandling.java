package br.com.curriculostar.core.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import br.com.curriculostar.jobs.exception.JobSourceUnavailableException;
import br.com.curriculostar.pdf.exception.ResumeGapsException;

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
			HttpStatus.BAD_REQUEST, new ErrorMessage("Dados inválidos", "A requisição tem dados inválidos."),
			HttpStatus.UNAUTHORIZED, new ErrorMessage("Não autenticado", "Você precisa entrar novamente para continuar."),
			HttpStatus.NOT_FOUND, new ErrorMessage("Não encontrado", "O recurso não foi encontrado."),
			HttpStatus.METHOD_NOT_ALLOWED, new ErrorMessage("Operação não permitida", "Operação não permitida."),
			HttpStatus.UNPROCESSABLE_CONTENT, new ErrorMessage("Não foi possível concluir", "Não foi possível concluir o pedido."),
			HttpStatus.BAD_GATEWAY, new ErrorMessage("Serviço externo indisponível", "Um serviço externo não respondeu."),
			HttpStatus.SERVICE_UNAVAILABLE, new ErrorMessage("Serviço indisponível", "O serviço está indisponível no momento."));

	@ExceptionHandler(ServiceUnavailableException.class)
	public ProblemDetail serviceUnavailable(ServiceUnavailableException e) {
		log.warn("Service unavailable: {}", e.getMessage(), e.getCause());
		return inPortuguese(ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE), e.getMessage());
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ProblemDetail resourceNotFound(ResourceNotFoundException e) {
		return inPortuguese(ProblemDetail.forStatus(HttpStatus.NOT_FOUND), e.getMessage());
	}

	@ExceptionHandler(ResumeGapsException.class)
	public ResponseEntity<ProblemDetail> resumeGaps(ResumeGapsException e) {
		ProblemDetail problem = inPortuguese(ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_CONTENT), e.getMessage());
		problem.setProperty("gaps", e.gaps());
		return ResponseEntity.unprocessableContent().contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
	}

	@ExceptionHandler(JobSourceUnavailableException.class)
	public ProblemDetail jobSourceUnavailable(JobSourceUnavailableException e) {
		return inPortuguese(ProblemDetail.forStatus(HttpStatus.BAD_GATEWAY), e.getMessage());
	}

	@ExceptionHandler(UnauthenticatedException.class)
	public ProblemDetail unauthenticated(UnauthenticatedException e) {
		log.info("Authentication rejected: {}", e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
		return inPortuguese(ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED), e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail unexpectedError(Exception e) {
		log.error("Unexpected error", e);
		return inPortuguese(ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR), null);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail body = inPortuguese(ProblemDetail.forStatus(HttpStatus.BAD_REQUEST), null);
		body.setProperty("fields", e.getBindingResult().getFieldErrors().stream()
				.map(error -> Map.of("field", error.getField(), "message", String.valueOf(error.getDefaultMessage())))
				.toList());
		return ResponseEntity.badRequest().body(body);
	}

	@Override
	protected ResponseEntity<Object> createResponseEntity(@Nullable Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		if (body instanceof ProblemDetail problem) {
			inPortuguese(problem, null);
		}
		return super.createResponseEntity(body, headers, status, request);
	}

	public static ProblemDetail inPortuguese(ProblemDetail problem, @Nullable String specificDetail) {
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
