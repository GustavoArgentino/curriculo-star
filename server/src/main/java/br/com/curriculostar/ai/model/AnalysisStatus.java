package br.com.curriculostar.ai.model;

import java.util.List;

public enum AnalysisStatus {
	PENDING,
	PROCESSING,
	COMPLETED,
	ERROR;

	public static final List<AnalysisStatus> IN_PROGRESS = List.of(PENDING, PROCESSING);
}
