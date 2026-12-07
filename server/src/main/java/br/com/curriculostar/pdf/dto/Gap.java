package br.com.curriculostar.pdf.dto;

import java.util.UUID;

public record Gap(String where, UUID cardId, String field, String excerpt) {
}
