package br.com.curriculostar.pdf.dto;

import java.util.UUID;

public record Gap(String where, UUID experienceId, String field, String excerpt) {
}
