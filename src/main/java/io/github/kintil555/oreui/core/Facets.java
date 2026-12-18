package io.github.kintil555.oreui.core;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Factory methods, mirroring {@code createFacet}, {@code useFacetMap} and {@code useFacetMap(..., [a, b])}. */
public final class Facets {
	private Facets() {}

	public static <T> WritableFacet<T> create(T initial) {
		return new WritableFacetImpl<>(initial, true);
	}

	/** A writable facet with no value until the first {@code set}. */
	public static <T> WritableFacet<T> empty() {
		return new WritableFacetImpl<>(null, false);
	}

	public static <T> Facet<T> constant(T value) {
		return new ConstantFacet<>(value);
	}

	@SuppressWarnings("unchecked")
	public static <T, R> Facet<R> map(Facet<T> source, Function<? super T, ? extends R> mapper) {
		return new DerivedFacet<>(List.of(source), args -> mapper.apply((T) args[0]));
	}

	@SuppressWarnings("unchecked")
	public static <A, B, R> Facet<R> combine(Facet<A> a, Facet<B> b, BiFunction<? super A, ? super B, ? extends R> combiner) {
		return new DerivedFacet<>(List.of(a, b), args -> combiner.apply((A) args[0], (B) args[1]));
	}

	/** General form: the function receives the current values in source order. */
	public static <R> Facet<R> combine(List<? extends Facet<?>> sources, Function<Object[], ? extends R> combiner) {
		return new DerivedFacet<>(List.copyOf(sources), combiner::apply);
	}
}
