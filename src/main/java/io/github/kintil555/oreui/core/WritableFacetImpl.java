package io.github.kintil555.oreui.core;

import java.util.Objects;

final class WritableFacetImpl<T> extends BaseFacet<T> implements WritableFacet<T> {
	private T value;
	private boolean has;

	WritableFacetImpl(T initial, boolean has) {
		this.value = initial;
		this.has = has;
	}

	@Override
	public boolean hasValue() {
		return has;
	}

	@Override
	public T get() {
		if (!has) {
			throw new IllegalStateException("Facet has no value yet");
		}
		return value;
	}

	@Override
	public void set(T newValue) {
		if (has && Objects.equals(value, newValue)) {
			return;
		}
		Scheduler.batch(() -> {
			value = newValue;
			has = true;
			notifyListeners(newValue);
		});
	}
}
