package io.github.kintil555.oreui.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * A facet computed from other facets. It only subscribes to its sources while it has observers
 * (like Facet's {@code startSubscription}), and recomputes through the {@link Scheduler}.
 */
final class DerivedFacet<T> extends BaseFacet<T> {
	private final List<Facet<?>> sources;
	private final Function<Object[], T> compute;
	private final List<Subscription> subscriptions = new ArrayList<>();
	private final Runnable recomputeTask = this::recompute;
	private boolean active;
	private boolean has;
	private T value;

	DerivedFacet(List<Facet<?>> sources, Function<Object[], T> compute) {
		this.sources = List.copyOf(sources);
		this.compute = compute;
	}

	private boolean allSourcesHaveValue() {
		for (Facet<?> source : sources) {
			if (!source.hasValue()) {
				return false;
			}
		}
		return true;
	}

	private T computeNow() {
		Object[] args = new Object[sources.size()];
		for (int i = 0; i < args.length; i++) {
			args[i] = sources.get(i).get();
		}
		return compute.apply(args);
	}

	@Override
	public boolean hasValue() {
		return active ? has : allSourcesHaveValue();
	}

	@Override
	public T get() {
		if (active) {
			if (!has) {
				throw new IllegalStateException("Facet has no value yet");
			}
			return value;
		}
		if (!allSourcesHaveValue()) {
			throw new IllegalStateException("Facet has no value yet");
		}
		return computeNow();
	}

	@Override
	protected void onFirstObserver() {
		active = true;
		for (Facet<?> source : sources) {
			subscriptions.add(source.observe(ignored -> Scheduler.schedule(recomputeTask)));
		}
		recompute();
	}

	@Override
	protected void onLastObserver() {
		for (Subscription subscription : subscriptions) {
			subscription.unsubscribe();
		}
		subscriptions.clear();
		active = false;
		has = false;
		value = null;
	}

	private void recompute() {
		if (!active || !allSourcesHaveValue()) {
			return;
		}
		T next = computeNow();
		if (has && Objects.equals(value, next)) {
			return;
		}
		value = next;
		has = true;
		notifyListeners(next);
	}
}
