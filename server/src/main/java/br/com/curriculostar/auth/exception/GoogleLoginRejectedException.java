package br.com.curriculostar.auth.exception;

import br.com.curriculostar.core.exception.UnauthenticatedException;

public class GoogleLoginRejectedException extends UnauthenticatedException {

	public GoogleLoginRejectedException(Throwable cause) {
		super("Não foi possível entrar com o Google. Tente de novo.", cause);
	}
}
