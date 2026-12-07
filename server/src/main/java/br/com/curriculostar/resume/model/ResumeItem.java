package br.com.curriculostar.resume.model;

import java.util.UUID;

public interface ResumeItem<D> {

	UUID getId();

	void update(D data, int position);
}
