package br.com.curriculostar.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Scores(int ats, int completeness, @JsonProperty("final") int finalScore) {
}
