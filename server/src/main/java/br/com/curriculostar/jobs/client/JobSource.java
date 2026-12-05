package br.com.curriculostar.jobs.client;

import java.util.List;

import br.com.curriculostar.jobs.dto.ExternalJob;

public interface JobSource {

	List<ExternalJob> search(String keyword, String city);
}
