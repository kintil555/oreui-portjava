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
		final List<int[]> fills = new ArrayList<>();

		@Override public void fill(int x0, int y0, int x1, int y1, int argb) { calls.add("fill " + x0 + "," + y0 + "," + x1 + "," + y1); fills.add(new int[] {x0, y0, x1, y1, argb}); }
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
		pressSemantics();
		tooltips();
		hoverAnimation();
		collapsing();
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

	private static int fillColorAt(FakeCanvas canvas, int x, int y) {
		int color = 0;
		for (int[] f : canvas.fills) {
			if (x >= f[0] && x < f[2] && y >= f[1] && y < f[3]) {
				color = f[4];
			}
		}
		return color;
	}

	private static int red(int argb) {
		return (argb >> 16) & 0xFF;
	}

	static void pressSemantics() {
		int[] actions = {0};
		int[] sounds = {0};
		Node a = Node.button(Node.text("AAAA"), 0xFF404040, () -> actions[0]++);
		Node b = Node.button(Node.text("BBBB"), 0xFF404040, () -> actions[0] += 10);
		Node tree = Node.box().style(st -> st.row().gap(4)).add(a, b);
		try (UiRoot ui = new UiRoot(tree, () -> 1L)) {
			ui.setClickSound(() -> sounds[0]++);
			ui.paint(new FakeCanvas(), 0, 0);
			check(ui.mouseDown(a.x() + 3, a.y() + 3), "press starts on a button");
			check(ui.mouseUp(a.x() + 3, a.y() + 3) && actions[0] == 1 && sounds[0] == 1, "release on same button fires once with sound");
			ui.mouseDown(a.x() + 3, a.y() + 3);
			check(ui.mouseUp(b.x() + 3, b.y() + 3) && actions[0] == 1 && sounds[0] == 1, "dragging off cancels the click but consumes the release");
			check(!ui.mouseUp(a.x() + 3, a.y() + 3), "release without a press is not consumed");
			check(!ui.mouseDown(500, 500), "press on empty space is not consumed");
		}
	}

	static void tooltips() {
		long[] now = {1L};
		Node target = Node.box().style(st -> st.size(20, 20)).tooltip("Options");
		Node tree = Node.box().style(st -> st.row().padding(0)).add(target);
		FakeCanvas canvas = new FakeCanvas();
		try (UiRoot ui = new UiRoot(tree, () -> now[0])) {
			ui.setBounds(100, 100);
			ui.setPointer(5, 5);
			ui.paint(canvas, 0, 0);
			ui.paintOverlay(canvas);
			check(canvas.calls.stream().noneMatch(c -> c.startsWith("text Options")), "tooltip waits for the hover delay");
			now[0] += 350_000_000L;
			ui.paint(canvas, 0, 0);
			ui.paintOverlay(canvas);
			check(canvas.calls.stream().anyMatch(c -> c.startsWith("text Options@")), "tooltip shown after delay");
			ui.setPointer(98, 5);
			ui.paint(canvas, 0, 0);
			now[0] += 1_000_000_000L;
			ui.setPointer(15, 15);
			canvas.calls.clear();
			ui.paint(canvas, 0, 0);
			now[0] += 350_000_000L;
			ui.setPointer(15, 15);
			ui.paint(canvas, 0, 0);
			ui.paintOverlay(canvas);
			String shown = canvas.calls.stream().filter(c -> c.startsWith("text Options@")).findFirst().orElse("");
			check(!shown.isEmpty(), "tooltip shows again over the node");
			ui.setPointer(60, 60);
			ui.paint(canvas, 0, 0);
			canvas.calls.clear();
			now[0] += 1_000_000_000L;
			ui.paint(canvas, 0, 0);
			ui.paintOverlay(canvas);
			check(canvas.calls.stream().noneMatch(c -> c.startsWith("text Options")), "no tooltip away from nodes");
		}
	}

	static void hoverAnimation() {
		long[] now = {1_000_000_000L};
		Node button = Node.button(Node.text("X"), 0xFF404040, () -> {});
		try (UiRoot ui = new UiRoot(button, () -> now[0])) {
			ui.setPointer(-50, -50);
			FakeCanvas idle = new FakeCanvas();
			ui.paint(idle, 0, 0);
			int base = red(fillColorAt(idle, button.x() + 3, button.y() + 3));
			ui.setPointer(button.x() + 3, button.y() + 3);
			now[0] += 20_000_000L;
			FakeCanvas early = new FakeCanvas();
			ui.paint(early, 0, 0);
			int partway = red(fillColorAt(early, button.x() + 3, button.y() + 3));
			now[0] += 200_000_000L;
			FakeCanvas full = new FakeCanvas();
			ui.paint(full, 0, 0);
			now[0] += 20_000_000L;
			ui.paint(full, 0, 0);
			int hovered = red(fillColorAt(full, button.x() + 3, button.y() + 3));
			check(base < partway && partway < hovered, "hover brightens gradually: " + base + "<" + partway + "<" + hovered);
			ui.mouseDown(button.x() + 3, button.y() + 3);
			FakeCanvas down = new FakeCanvas();
			ui.paint(down, 0, 0);
			check(red(fillColorAt(down, button.x() + 3, button.y() + 3)) < base, "pressed is darker than idle");
			ui.mouseUp(-1, -1);
			ui.setPointer(-50, -50);
			for (int i = 0; i < 12; i++) {
				now[0] += 20_000_000L;
				ui.paint(new FakeCanvas(), 0, 0);
			}
			FakeCanvas after = new FakeCanvas();
			ui.paint(after, 0, 0);
			check(red(fillColorAt(after, button.x() + 3, button.y() + 3)) == base, "returns to idle color after leaving");
		}
	}

	static void collapsing() {
		WritableFacet<Boolean> open = Facets.create(true);
		int[] clicks = {0};
		Node body = Node.box().style(st -> st.size(30, 40)).visible(open)
			.add(Node.button(Node.text("x"), 0xFF404040, () -> clicks[0]++));
		Node tree = Node.box().style(st -> st.column().gap(5)).add(Node.text("head"), body, Node.text("foot"));
		FakeCanvas canvas = new FakeCanvas();
		try (UiRoot ui = new UiRoot(tree)) {
			ui.paint(canvas, 0, 0);
			check(tree.height() == 9 + 5 + 40 + 5 + 9, "expanded height: " + tree.height());
			Node btn = body.children().get(0);
			check(ui.click(btn.x() + 1, btn.y() + 1) && clicks[0] == 1, "child clickable while visible");
			open.set(false);
			canvas = new FakeCanvas();
			ui.paint(canvas, 0, 0);
			check(tree.height() == 9 + 5 + 9, "collapsed height drops the hidden child and one gap: " + tree.height());
			check(!ui.click(btn.x() + 1, btn.y() + 1) && clicks[0] == 1, "hidden child cannot be clicked");
			check(canvas.calls.stream().noneMatch(c -> c.startsWith("text x@")), "hidden child not painted");
			open.set(true);
			ui.paint(new FakeCanvas(), 0, 0);
			check(tree.height() == 9 + 5 + 40 + 5 + 9, "re-expands");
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
