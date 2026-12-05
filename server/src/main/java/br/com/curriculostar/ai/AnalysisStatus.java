package br.com.curriculostar.ai;

import java.util.List;

public enum AnalysisStatus {
	PENDING,
	PROCESSING,
	COMPLETED,
	ERROR;

	static final List<AnalysisStatus> IN_PROGRESS = List.of(PENDING, PROCESSING);
}
