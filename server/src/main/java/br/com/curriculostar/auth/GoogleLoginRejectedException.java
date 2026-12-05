package br.com.curriculostar.auth;

import br.com.curriculostar.shared.UnauthenticatedException;

public class GoogleLoginRejectedException extends UnauthenticatedException {

	public GoogleLoginRejectedException(Throwable cause) {
		super("Não foi possível entrar com o Google. Tente de novo.", cause);
	}
}
