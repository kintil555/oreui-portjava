package io.github.kintil555.oreui.core;

/** Handle returned by {@link Facet#observe}. Calling it more than once is safe. */
@FunctionalInterface
public interface Subscription {
	Subscription NOOP = () -> {};

	void unsubscribe();
}
