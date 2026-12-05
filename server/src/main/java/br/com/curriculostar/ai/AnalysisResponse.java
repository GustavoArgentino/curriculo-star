package br.com.curriculostar.ai;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonRawValue;

public record AnalysisResponse(
		UUID id,
		AnalysisType type,
		AnalysisStatus status,
		@JsonRawValue String result,
		String error) {

	static AnalysisResponse from(Analysis analysis) {
		return new AnalysisResponse(analysis.getId(), analysis.getType(), analysis.getStatus(), analysis.getResult(),
				analysis.getError());
	}
}
