package io.github.kintil555.oreui.core;

import java.util.function.UnaryOperator;

public interface WritableFacet<T> extends Facet<T> {
	void set(T value);

	/** @throws IllegalStateException when there is no value yet */
	default void update(UnaryOperator<T> updater) {
		set(updater.apply(get()));
	}
}
