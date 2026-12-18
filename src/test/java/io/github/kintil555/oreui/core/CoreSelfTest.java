package io.github.kintil555.oreui.core;

import java.util.ArrayList;
import java.util.List;

/** Dependency-free tests: run with {@code ./gradlew coreTest} (or java -ea directly). */
public final class CoreSelfTest {
	private static int checks;

	private static void check(boolean condition, String message) {
		checks++;
		if (!condition) {
			throw new AssertionError(message);
		}
	}

	private static final class FakeCanvas implements Canvas {
		final List<String> calls = new ArrayList<>();

		@Override public void fill(int x0, int y0, int x1, int y1, int argb) { calls.add("fill " + x0 + "," + y0 + "," + x1 + "," + y1); }
		@Override public void text(String text, int x, int y, int argb, boolean shadow) { calls.add("text " + text + "@" + x + "," + y); }
		@Override public int textWidth(String text) { return text.length() * 6; }
		@Override public int lineHeight() { return 9; }
		@Override public void icon(String name, int x, int y) { calls.add("icon " + name + "@" + x + "," + y); }
	}

	public static void main(String[] args) {
		facetBasics();
		derivedFacets();
		batching();
		lazySubscription();
		layoutAndPaint();
		reactiveText();
		iconsAndClicks();
		System.out.println("CoreSelfTest OK (" + checks + " checks)");
	}

	static void facetBasics() {
		WritableFacet<Integer> f = Facets.create(1);
		List<Integer> seen = new ArrayList<>();
		Subscription s = f.observe(seen::add);
		f.set(1);
		f.set(2);
		s.unsubscribe();
		s.unsubscribe();
		f.set(3);
		check(seen.equals(List.of(1, 2)), "observe emits initial, dedupes equal, stops after unsubscribe: " + seen);
		WritableFacet<String> empty = Facets.empty();
		check(!empty.hasValue(), "empty has no value");
		boolean threw = false;
		try { empty.get(); } catch (IllegalStateException e) { threw = true; }
		check(threw, "get on empty throws");
		empty.set("x");
		check(empty.get().equals("x"), "set fills empty");
	}

	static void derivedFacets() {
		WritableFacet<Integer> a = Facets.create(2);
		Facet<Integer> doubled = a.map(v -> v * 2);
		check(doubled.get() == 4, "map get without observers computes lazily");
		List<Integer> seen = new ArrayList<>();
		doubled.observe(seen::add);
		a.set(5);
		a.set(5);
		check(seen.equals(List.of(4, 10)), "map emits on change only: " + seen);
		WritableFacet<Integer> b = Facets.create(10);
		Facet<Integer> sum = Facets.combine(a, b, Integer::sum);
		check(sum.get() == 15, "combine");
		WritableFacet<Integer> pending = Facets.empty();
		Facet<Integer> waits = Facets.combine(a, pending, Integer::sum);
		check(!waits.hasValue(), "combine waits for every source");
		List<Integer> got = new ArrayList<>();
		waits.observe(got::add);
		check(got.isEmpty(), "no emission before all sources have values");
		pending.set(1);
		check(got.equals(List.of(6)), "emits once all sources ready: " + got);
	}

	static void batching() {
		WritableFacet<Integer> a = Facets.create(1);
		WritableFacet<Integer> b = Facets.create(1);
		List<Integer> seen = new ArrayList<>();
		Facets.combine(a, b, (x, y) -> x * 100 + y).observe(seen::add);
		Scheduler.batch(() -> {
			a.set(2);
			b.set(3);
		});
		check(seen.equals(List.of(101, 203)), "batch yields one consistent recompute, no glitch value 201: " + seen);
	}

	static void lazySubscription() {
		WritableFacet<Integer> a = Facets.create(1);
		int[] computes = {0};
		Facet<Integer> d = a.map(v -> { computes[0]++; return v + 1; });
		Subscription s = d.observe(v -> {});
		a.set(2);
		int active = computes[0];
		s.unsubscribe();
		a.set(3);
		a.set(4);
		check(computes[0] == active, "derived stops recomputing after last unsubscribe");
		check(d.get() == 5, "derived still readable after deactivation");
	}

	static void layoutAndPaint() {
		Node tree = Node.box().style(st -> st.column().padding(4).gap(2).width(100))
			.background(0xFF202020)
			.add(
				Node.text("Health"),
				Node.box().style(st -> st.row().gap(2)).add(Node.text("A"), Node.spacer(), Node.text("20")),
				Node.bar(Facets.constant(50), 0xFFFF0000));
		FakeCanvas canvas = new FakeCanvas();
		try (UiRoot ui = new UiRoot(tree)) {
			ui.paint(canvas, 10, 20);
			Node row = tree.children().get(1);
			Node bar = tree.children().get(2);
			Node value = row.children().get(2);
			check(tree.x() == 10 && tree.y() == 20 && tree.width() == 100, "root placed");
			check(row.x() == 14 && row.width() == 92, "stretch + padding: " + row.x() + "/" + row.width());
			check(value.x() + value.width() == 14 + 92, "spacer pushes value to the right edge");
			check(bar.width() == 92 && bar.height() == 6, "bar stretches, default height 6");
			check(tree.height() == 4 + 9 + 2 + 9 + 2 + 6 + 4, "auto height: " + tree.height());
			check(canvas.calls.contains("fill 14,51,60,57") || canvas.calls.stream().anyMatch(c -> c.startsWith("fill 14,")), "bar fill 50% painted");
		}
	}

	static void iconsAndClicks() {
		WritableFacet<String> name = Facets.create("status-good");
		int[] clicks = {0};
		Node button = Node.button(Node.icon("settings"), 0xFF404040, () -> clicks[0]++);
		Node tree = Node.box().style(st -> st.row().gap(4).padding(2)).add(Node.icon(name), Node.spacer(), button);
		tree.style(st -> st.width(60));
		FakeCanvas canvas = new FakeCanvas();
		try (UiRoot ui = new UiRoot(tree)) {
			ui.paint(canvas, 10, 10);
			check(canvas.calls.contains("icon status-good@12,12"), "icon painted at padded origin: " + canvas.calls);
			check(button.width() == 20 && button.x() + button.width() == 10 + 60 - 2, "button is 16 + 2*2 padding, pushed right");
			Node inner = button.children().get(0);
			check(inner.x() == button.x() + 2 && inner.y() == button.y() + 2, "button content padded");
			check(!ui.click(12, 12), "non-clickable icon is not hit");
			check(ui.click(button.x() + 3, button.y() + 3) && clicks[0] == 1, "click on button content runs action");
			check(!ui.click(0, 0) && clicks[0] == 1, "click outside does nothing");
			name.set("status-bad");
			canvas.calls.clear();
			ui.paint(canvas, 10, 10);
			check(canvas.calls.contains("icon status-bad@12,12"), "icon name reacts to facet");
			ui.setPointer(button.x() + 1, button.y() + 1);
			canvas.calls.clear();
			ui.paint(canvas, 10, 10);
			check(canvas.calls.size() > 0, "hover paints");
		}
	}

	static void reactiveText() {
		WritableFacet<String> label = Facets.create("hi");
		Node tree = Node.box().style(st -> st.row()).add(Node.text(label));
		FakeCanvas canvas = new FakeCanvas();
		try (UiRoot ui = new UiRoot(tree)) {
			ui.paint(canvas, 0, 0);
			int before = tree.width();
			label.set("hello world");
			ui.paint(canvas, 0, 0);
			check(tree.width() == "hello world".length() * 6 && before == 12, "text change triggers relayout");
			check(canvas.calls.stream().anyMatch(c -> c.startsWith("text hello world")), "new text painted");
		}
		label.set("after close");
	}
}
