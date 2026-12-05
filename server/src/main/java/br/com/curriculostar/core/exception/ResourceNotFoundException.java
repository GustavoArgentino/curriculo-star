package br.com.curriculostar.core.exception;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException() {
		super("O recurso não foi encontrado.");
	}
}
