package br.com.curriculostar.resume.service;

import java.util.List;

public record Reconciliation<S, T>(List<ReconciledItem<S, T>> items, List<S> removed) {
}
