package br.com.curriculostar.ai.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonRawValue;

import br.com.curriculostar.ai.model.Analysis;
import br.com.curriculostar.ai.model.AnalysisStatus;
import br.com.curriculostar.ai.model.AnalysisType;

public record AnalysisResponse(
		UUID id,
		AnalysisType type,
		AnalysisStatus status,
		@JsonRawValue String result,
		String error) {

	public static AnalysisResponse from(Analysis analysis) {
		return new AnalysisResponse(analysis.getId(), analysis.getType(), analysis.getStatus(), analysis.getResult(),
				analysis.getError());
	}
}
