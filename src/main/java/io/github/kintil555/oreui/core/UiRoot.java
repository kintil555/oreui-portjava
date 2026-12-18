package io.github.kintil555.oreui.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * Owns a node tree: keeps layout in sync with facet changes, animates hover, tracks press state,
 * routes clicks, and paints the tree plus a tooltip overlay onto a {@link Canvas}.
 */
public final class UiRoot implements AutoCloseable {
	private static final int DEFAULT_BAR_HEIGHT = 6;
	private static final float HOVER_MILLIS = 120.0F;
	private static final long TOOLTIP_DELAY_NANOS = 300_000_000L;
	private static final long MAX_FRAME_NANOS = 100_000_000L;

	private static final int TOOLTIP_BG = 0xFF1E1E1F;
	private static final int TOOLTIP_BORDER = 0xFF5A5B5C;
	private static final int TOOLTIP_TEXT = 0xFFFFFFFF;

	private final Node root;
	private final LongSupplier clock;
	private final List<Subscription> subscriptions = new ArrayList<>();
	private boolean layoutDirty = true;
	private int lastX = Integer.MIN_VALUE;
	private int lastY = Integer.MIN_VALUE;
	private int pointerX = Integer.MIN_VALUE;
	private int pointerY = Integer.MIN_VALUE;
	private int boundsW;
	private int boundsH;
	private Runnable clickSound = () -> {};
	private Node pressed;
	private Node tooltipNode;
	private long tooltipSince;
	private long lastFrame;

	public UiRoot(Node root) {
		this(root, System::nanoTime);
	}

	/** @param clock monotonic time in nanoseconds; injectable for tests */
	public UiRoot(Node root, LongSupplier clock) {
		this.root = root;
		this.clock = clock;
		mount(root);
	}

	private void mount(Node node) {
		if (node.kind == Node.Kind.TEXT || node.kind == Node.Kind.ICON) {
			subscriptions.add(node.text.observe(value -> layoutDirty = true));
		}
		if (node.visible != null) {
			subscriptions.add(node.visible.observe(value -> layoutDirty = true));
		}
		// Keep every property facet active so derived facets stay subscribed while the tree is alive.
		subscriptions.add(node.color.observe(value -> {}));
		subscriptions.add(node.percent.observe(value -> {}));
		if (node.background != null) {
			subscriptions.add(node.background.observe(value -> {}));
		}
		if (node.border != null) {
			subscriptions.add(node.border.observe(value -> {}));
		}
		if (node.tooltip != null) {
			subscriptions.add(node.tooltip.observe(value -> {}));
		}
		for (Node child : node.children) {
			mount(child);
		}
	}

	public Node root() {
		return root;
	}

	// ---- input ----

	/** Pointer position, used for hover, tooltips and the hover animation. Call before {@link #paint}. */
	public void setPointer(int x, int y) {
		this.pointerX = x;
		this.pointerY = y;
	}

	/** Screen size, used to keep tooltips on screen. */
	public void setBounds(int width, int height) {
		this.boundsW = width;
		this.boundsH = height;
	}

	/** Called when a button action fires, e.g. to play the UI click sound. */
	public void setClickSound(Runnable sound) {
		this.clickSound = sound;
	}

	/** Starts a press on the topmost clickable node under (x, y). Returns whether one was hit. */
	public boolean mouseDown(int x, int y) {
		pressed = hitTest(root, x, y, true);
		return pressed != null;
	}

	/**
	 * Ends a press. The action fires only when released over the node that was pressed (so dragging
	 * away cancels it). Returns whether a press was in progress, i.e. whether the event is consumed.
	 */
	public boolean mouseUp(int x, int y) {
		Node node = pressed;
		pressed = null;
		if (node == null) {
			return false;
		}
		if (hitTest(root, x, y, true) == node) {
			clickSound.run();
			node.onClick.run();
		}
		return true;
	}

	/** Press and release at the same point. */
	public boolean click(int x, int y) {
		return mouseDown(x, y) && mouseUp(x, y);
	}

	private static boolean isVisible(Node node) {
		return node.visible == null || !node.visible.hasValue() || node.visible.get();
	}

	private static boolean contains(Node node, int x, int y) {
		return x >= node.x && y >= node.y && x < node.x + node.w && y < node.y + node.h;
	}

	/** Topmost visible node under (x, y); with {@code clickable} only nodes that have an action. */
	private static Node hitTest(Node node, int x, int y, boolean clickable) {
		if (!isVisible(node) || !contains(node, x, y)) {
			return null;
		}
		for (int i = node.children.size() - 1; i >= 0; i--) {
			Node hit = hitTest(node.children.get(i), x, y, clickable);
			if (hit != null) {
				return hit;
			}
		}
		boolean match = clickable ? node.onClick != null : node.tooltip != null;
		return match ? node : null;
	}

	// ---- painting ----

	/** Lays out (when needed) with the root's top-left at (x, y), using its preferred size, and paints. */
	public void paint(Canvas canvas, int x, int y) {
		if (layoutDirty || x != lastX || y != lastY) {
			measure(root, canvas);
			arrange(root, x, y, root.prefW, root.prefH);
			layoutDirty = false;
			lastX = x;
			lastY = y;
		}
		long now = clock.getAsLong();
		float dtMillis = lastFrame == 0 ? 0 : Math.min(now - lastFrame, MAX_FRAME_NANOS) / 1_000_000.0F;
		lastFrame = now;
		Node tip = hitTest(root, pointerX, pointerY, false);
		if (tip != tooltipNode) {
			tooltipNode = tip;
			tooltipSince = now;
		}
		draw(root, canvas, dtMillis);
	}

	/** Paints the tooltip, if any. Call after everything else that should sit below it. */
	public void paintOverlay(Canvas canvas) {
		if (tooltipNode == null || !isVisible(tooltipNode) || clock.getAsLong() - tooltipSince < TOOLTIP_DELAY_NANOS) {
			return;
		}
		String text = tooltipNode.tooltip.get();
		int w = canvas.textWidth(text) + 8;
		int h = canvas.lineHeight() + 8;
		int x = pointerX + 12;
		int y = pointerY - 12;
		if (boundsW > 0 && x + w > boundsW) {
			x = pointerX - 12 - w;
		}
		if (boundsH > 0) {
			y = Math.min(y, boundsH - h);
		}
		x = Math.max(0, x);
		y = Math.max(0, y);
		canvas.fill(x, y, x + w, y + h, TOOLTIP_BORDER);
		canvas.fill(x + 1, y + 1, x + w - 1, y + h - 1, TOOLTIP_BG);
		canvas.text(text, x + 4, y + 4, TOOLTIP_TEXT, false);
	}

	public int preferredWidth(Canvas canvas) {
		measure(root, canvas);
		return root.prefW;
	}

	public int preferredHeight(Canvas canvas) {
		measure(root, canvas);
		return root.prefH;
	}

	private static boolean isRow(Node node) {
		return node.style.direction == Style.Direction.ROW;
	}

	private void measure(Node node, Canvas canvas) {
		int w;
		int h;
		switch (node.kind) {
			case TEXT -> {
				w = canvas.textWidth(node.text.get());
				h = canvas.lineHeight();
			}
			case ICON -> {
				w = Node.ICON_SIZE;
				h = Node.ICON_SIZE;
			}
			case BAR -> {
				w = 0;
				h = DEFAULT_BAR_HEIGHT;
			}
			default -> {
				int main = 0;
				int cross = 0;
				int shown = 0;
				boolean row = isRow(node);
				for (Node child : node.children) {
					if (!isVisible(child)) {
						continue;
					}
					measure(child, canvas);
					shown++;
					main += row ? child.prefW : child.prefH;
					cross = Math.max(cross, row ? child.prefH : child.prefW);
				}
				if (shown > 0) {
					main += node.style.gap * (shown - 1);
				}
				w = (row ? main : cross) + node.style.padLeft + node.style.padRight;
				h = (row ? cross : main) + node.style.padTop + node.style.padBottom;
			}
		}
		node.prefW = node.style.width >= 0 ? node.style.width : w;
		node.prefH = node.style.height >= 0 ? node.style.height : h;
	}

	private void arrange(Node node, int x, int y, int w, int h) {
		node.x = x;
		node.y = y;
		node.w = w;
		node.h = h;
		if (node.kind != Node.Kind.BOX) {
			return;
		}
		Style s = node.style;
		boolean row = isRow(node);
		int innerX = x + s.padLeft;
		int innerY = y + s.padTop;
		int innerW = Math.max(0, w - s.padLeft - s.padRight);
		int innerH = Math.max(0, h - s.padTop - s.padBottom);
		int mainSize = row ? innerW : innerH;
		int crossSize = row ? innerH : innerW;

		int shown = 0;
		int used = 0;
		int totalGrow = 0;
		for (Node child : node.children) {
			if (!isVisible(child)) {
				continue;
			}
			shown++;
			used += row ? child.prefW : child.prefH;
			totalGrow += child.style.grow;
		}
		if (shown == 0) {
			return;
		}
		used += s.gap * (shown - 1);
		int freeLeft = Math.max(0, mainSize - used);
		int growLeft = totalGrow;

		int cursor = row ? innerX : innerY;
		for (Node child : node.children) {
			if (!isVisible(child)) {
				continue;
			}
			int childMain = row ? child.prefW : child.prefH;
			if (child.style.grow > 0 && growLeft > 0) {
				int extra = freeLeft * child.style.grow / growLeft;
				childMain += extra;
				freeLeft -= extra;
				growLeft -= child.style.grow;
			}
			int childCrossPref = row ? child.prefH : child.prefW;
			int childCross = s.align == Style.Align.STRETCH ? crossSize : Math.min(childCrossPref, crossSize);
			int crossOffset = switch (s.align) {
				case CENTER -> (crossSize - childCross) / 2;
				case END -> crossSize - childCross;
				default -> 0;
			};
			if (row) {
				arrange(child, cursor, innerY + crossOffset, childMain, childCross);
			} else {
				arrange(child, innerX + crossOffset, cursor, childCross, childMain);
			}
			cursor += childMain + s.gap;
		}
	}

	private void draw(Node node, Canvas canvas, float dtMillis) {
		if (!isVisible(node)) {
			return;
		}
		int x0 = node.x;
		int y0 = node.y;
		int x1 = x0 + node.w;
		int y1 = y0 + node.h;
		if (node.background != null) {
			int bg = node.background.get();
			if (node.onClick != null) {
				boolean target = node == pressed || contains(node, pointerX, pointerY);
				float step = dtMillis / HOVER_MILLIS;
				node.hover = Math.max(0.0F, Math.min(1.0F, node.hover + (target ? step : -step)));
				bg = Colors.scale(bg, node == pressed ? 0.75F : 1.0F + 0.3F * node.hover);
			}
			canvas.fill(x0, y0, x1, y1, bg);
			if (node.style.bevel) {
				canvas.fill(x0, y0, x1, y0 + 1, Colors.scale(bg, 1.45F));
				canvas.fill(x0, y0 + 1, x0 + 1, y1, Colors.scale(bg, 1.45F));
				canvas.fill(x0 + 1, y1 - 1, x1, y1, Colors.scale(bg, 0.55F));
				canvas.fill(x1 - 1, y0 + 1, x1, y1 - 1, Colors.scale(bg, 0.55F));
			}
		}
		if (node.border != null) {
			canvas.outline(x0, y0, node.w, node.h, node.border.get());
		}
		switch (node.kind) {
			case TEXT -> canvas.text(node.text.get(), x0, y0 + (node.h - canvas.lineHeight()) / 2, node.color.get(), false);
			case ICON -> canvas.icon(node.text.get(), x0, y0);
			case BAR -> {
				int inset = node.border != null ? 1 : 0;
				int pct = Math.max(0, Math.min(100, node.percent.get()));
				int fillWidth = (node.w - 2 * inset) * pct / 100;
				if (fillWidth > 0) {
					canvas.fill(x0 + inset, y0 + inset, x0 + inset + fillWidth, y1 - inset, node.color.get());
				}
			}
			default -> {
				for (Node child : node.children) {
					draw(child, canvas, dtMillis);
				}
			}
		}
	}

	@Override
	public void close() {
		for (Subscription subscription : subscriptions) {
			subscription.unsubscribe();
		}
		subscriptions.clear();
		pressed = null;
		tooltipNode = null;
	}
}
