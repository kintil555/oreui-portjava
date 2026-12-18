package io.github.kintil555.oreui.core;

import java.util.Objects;
import java.util.function.Consumer;

final class ConstantFacet<T> implements Facet<T> {
	private final T value;

	ConstantFacet(T value) {
		this.value = value;
	}

	@Override
	public boolean hasValue() {
		return true;
	}

	@Override
	public T get() {
		return value;
	}

	@Override
	public Subscription observe(Consumer<? super T> listener) {
		Objects.requireNonNull(listener, "listener").accept(value);
		return Subscription.NOOP;
	}
}
