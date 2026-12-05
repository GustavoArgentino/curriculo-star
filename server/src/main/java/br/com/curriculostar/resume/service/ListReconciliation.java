package br.com.curriculostar.resume.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import br.com.curriculostar.core.exception.ResourceNotFoundException;

public final class ListReconciliation {

	private ListReconciliation() {
	}

	public static <S, T> Reconciliation<S, T> reconcile(List<S> saved, Function<S, UUID> savedId, List<T> sent,
			Function<T, UUID> sentId) {
		Map<UUID, S> available = new LinkedHashMap<>();
		saved.forEach(item -> available.put(savedId.apply(item), item));
		List<ReconciledItem<S, T>> items = new ArrayList<>();
		for (T item : sent) {
			UUID id = sentId.apply(item);
			if (id == null) {
				items.add(new ReconciledItem<>(null, item));
			} else if (available.containsKey(id)) {
				items.add(new ReconciledItem<>(available.remove(id), item));
			} else {
				throw new ResourceNotFoundException();
			}
		}
		return new Reconciliation<>(items, List.copyOf(available.values()));
	}
}
