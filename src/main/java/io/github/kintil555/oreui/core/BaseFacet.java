package io.github.kintil555.oreui.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

abstract class BaseFacet<T> implements Facet<T> {
	private final List<Consumer<? super T>> listeners = new ArrayList<>();

	@Override
	public final Subscription observe(Consumer<? super T> listener) {
		Objects.requireNonNull(listener, "listener");
		if (listeners.isEmpty()) {
			onFirstObserver();
		}
		listeners.add(listener);
		if (hasValue()) {
			listener.accept(get());
		}
		boolean[] done = {false};
		return () -> {
			if (done[0]) {
				return;
			}
			done[0] = true;
			if (listeners.remove(listener) && listeners.isEmpty()) {
				onLastObserver();
			}
		};
	}

	protected final void notifyListeners(T value) {
		for (Consumer<? super T> listener : new ArrayList<>(listeners)) {
			if (listeners.contains(listener)) {
				listener.accept(value);
			}
		}
	}

	protected void onFirstObserver() {}

	protected void onLastObserver() {}
}
