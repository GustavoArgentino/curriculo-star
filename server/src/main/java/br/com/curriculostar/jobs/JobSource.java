package br.com.curriculostar.jobs;

import java.util.List;

public interface JobSource {

	List<ExternalJob> search(String keyword, String city);
}
