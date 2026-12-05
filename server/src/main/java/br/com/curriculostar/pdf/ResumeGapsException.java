package br.com.curriculostar.pdf;

import java.util.List;

public class ResumeGapsException extends RuntimeException {

	private final transient List<Gap> gaps;

	public ResumeGapsException(List<Gap> gaps) {
		super("Complete as lacunas [entre colchetes] antes de gerar o PDF.");
		this.gaps = List.copyOf(gaps);
	}

	public List<Gap> gaps() {
		return gaps;
	}
}
