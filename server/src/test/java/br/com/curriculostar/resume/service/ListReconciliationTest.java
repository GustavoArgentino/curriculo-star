package br.com.curriculostar.resume.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.curriculostar.core.exception.ResourceNotFoundException;

class ListReconciliationTest {

	private record Saved(UUID id, String text) {
	}

	private record Sent(UUID id, String text) {
	}

	private final Saved first = new Saved(UUID.randomUUID(), "first");
	private final Saved second = new Saved(UUID.randomUUID(), "second");

	private Reconciliation<Saved, Sent> reconcile(List<Saved> saved, List<Sent> sent) {
		return ListReconciliation.reconcile(saved, Saved::id, sent, Sent::id);
	}

	@Test
	void itemWithASavedIdUpdatesThatItem() {
		Sent edited = new Sent(first.id(), "edited");

		Reconciliation<Saved, Sent> result = reconcile(List.of(first), List.of(edited));

		assertThat(result.items()).containsExactly(new ReconciledItem<>(first, edited));
		assertThat(result.removed()).isEmpty();
	}

	@Test
	void itemWithoutIdIsCreated() {
		Sent created = new Sent(null, "new");

		Reconciliation<Saved, Sent> result = reconcile(List.of(), List.of(created));

		assertThat(result.items()).containsExactly(new ReconciledItem<>(null, created));
	}

	@Test
	void savedItemMissingFromTheListIsRemoved() {
		Sent kept = new Sent(second.id(), "second");

		Reconciliation<Saved, Sent> result = reconcile(List.of(first, second), List.of(kept));

		assertThat(result.removed()).containsExactly(first);
		assertThat(result.items()).extracting(ReconciledItem::saved).containsExactly(second);
	}

	@Test
	void itemsFollowTheOrderSent() {
		Sent created = new Sent(null, "new");
		Sent secondFirst = new Sent(second.id(), "second");
		Sent firstLast = new Sent(first.id(), "first");

		Reconciliation<Saved, Sent> result = reconcile(List.of(first, second),
				List.of(secondFirst, created, firstLast));

		assertThat(result.items()).extracting(ReconciledItem::sent).containsExactly(secondFirst, created, firstLast);
	}

	@Test
	void emptyListRemovesEverything() {
		Reconciliation<Saved, Sent> result = reconcile(List.of(first, second), List.of());

		assertThat(result.items()).isEmpty();
		assertThat(result.removed()).containsExactlyInAnyOrder(first, second);
	}

	@Test
	void idFromAnotherListIsNotFound() {
		Sent foreign = new Sent(UUID.randomUUID(), "foreign");

		assertThatThrownBy(() -> reconcile(List.of(first), List.of(foreign)))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void sameIdSentTwiceIsNotFound() {
		Sent once = new Sent(first.id(), "once");
		Sent twice = new Sent(first.id(), "twice");

		assertThatThrownBy(() -> reconcile(List.of(first), List.of(once, twice)))
				.isInstanceOf(ResourceNotFoundException.class);
	}
}
