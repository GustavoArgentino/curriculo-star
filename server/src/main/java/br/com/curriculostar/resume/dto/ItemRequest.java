package br.com.curriculostar.resume.dto;

import java.util.UUID;

public interface ItemRequest<D> {

	UUID id();

	D data();
}
