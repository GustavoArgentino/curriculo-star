package br.com.curriculostar.pdf.dto;

import java.util.UUID;

public record Gap(String where, UUID experienceId, UUID educationId, String field, String excerpt) {
}
