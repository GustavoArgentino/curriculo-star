package br.com.curriculostar.core.exception;

public class UnauthenticatedException extends RuntimeException {

	public UnauthenticatedException(String message, Throwable cause) {
		super(message, cause);
	}
}
