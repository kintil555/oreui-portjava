package io.github.kintil555.oreui.core;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Java port of the Facet concept from Mojang's {@code @react-facet/core} (Ore UI):
 * an observable value that may not have a value yet.
 *
 * <p>Facets are <b>not thread safe</b>: use them from the render thread only.
 * Values must be treated as immutable, because change detection uses {@code equals}.
 */
public interface Facet<T> {
	/** Whether a value is currently available (the equivalent of Facet's NO_VALUE check). */
	boolean hasValue();

	/** @throws IllegalStateException when {@link #hasValue()} is false */
	T get();

	/**
	 * Subscribes to changes. The listener is called immediately when a value is available,
	 * then on every change.
	 */
	Subscription observe(Consumer<? super T> listener);

	default <R> Facet<R> map(Function<? super T, ? extends R> mapper) {
		return Facets.map(this, mapper);
	}
}
