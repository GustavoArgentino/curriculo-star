package br.com.curriculostar.shared;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException() {
		super("O recurso não foi encontrado.");
	}
}
