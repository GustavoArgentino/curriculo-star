package br.com.curriculostar.pdf.dto;

import java.util.List;

public record DocumentExperience(String title, String subtitle, String context, List<String> topics) {
}
