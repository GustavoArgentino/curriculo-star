package br.com.curriculostar.ai.exception;

public class AiFailureException extends RuntimeException {

	public AiFailureException(String message, Throwable cause) {
		super(message, cause);
	}
}
