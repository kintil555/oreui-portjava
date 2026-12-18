package io.github.kintil555.oreui.core;

import java.util.Iterator;
import java.util.LinkedHashSet;

/**
 * Port of the batching scheduler of {@code @react-facet/core}. Derived facets recompute through
 * {@link #schedule}, so when several source facets change inside one {@link #batch}, each derived
 * facet recomputes once, after all writes, and never observes a half-updated state.
 */
public final class Scheduler {
	private static final LinkedHashSet<Runnable> QUEUE = new LinkedHashSet<>();
	private static int depth;
	private static boolean flushing;

	private Scheduler() {}

	/** Runs {@code work}; derived facets recompute once when the outermost batch ends. */
	public static void batch(Runnable work) {
		depth++;
		try {
			work.run();
		} finally {
			depth--;
			if (depth == 0) {
				flush();
			}
		}
	}

	/** Runs the task now when idle, otherwise queues it (deduplicated) until the batch ends. */
	static void schedule(Runnable task) {
		if (depth == 0 && !flushing) {
			task.run();
		} else {
			QUEUE.add(task);
		}
	}

	private static void flush() {
		if (flushing) {
			return;
		}
		flushing = true;
		try {
			while (!QUEUE.isEmpty()) {
				Iterator<Runnable> it = QUEUE.iterator();
				Runnable task = it.next();
				it.remove();
				task.run();
			}
		} finally {
			flushing = false;
			QUEUE.clear();
		}
	}
}
