package br.com.curriculostar.auth.exception;

public class GoogleLoginRejectedException extends RuntimeException {

	public GoogleLoginRejectedException(Throwable cause) {
		super("Não foi possível entrar com o Google. Tente de novo.", cause);
	}
}
