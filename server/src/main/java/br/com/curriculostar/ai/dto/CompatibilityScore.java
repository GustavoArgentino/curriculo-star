package br.com.curriculostar.ai.dto;

import java.util.UUID;

public record CompatibilityScore(UUID jobId, int score) {
}
