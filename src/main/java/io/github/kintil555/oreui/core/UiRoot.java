package io.github.kintil555.oreui.core;

import java.util.ArrayList;
import java.util.List;

/** Owns a node tree: keeps layout in sync with facet changes and paints it onto a {@link Canvas}. */
public final class UiRoot implements AutoCloseable {
	private static final int DEFAULT_BAR_HEIGHT = 6;

	private final Node root;
	private final List<Subscription> subscriptions = new ArrayList<>();
	private boolean layoutDirty = true;
	private int lastX = Integer.MIN_VALUE;
	private int lastY = Integer.MIN_VALUE;
	private int pointerX = Integer.MIN_VALUE;
	private int pointerY = Integer.MIN_VALUE;

	public UiRoot(Node root) {
		this.root = root;
		mount(root);
	}

	private void mount(Node node) {
		if (node.kind == Node.Kind.TEXT || node.kind == Node.Kind.ICON) {
			subscriptions.add(node.text.observe(value -> layoutDirty = true));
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
		for (Node child : node.children) {
			mount(child);
		}
	}

	public Node root() {
		return root;
	}

	/** Sets the pointer position used for hover highlighting (call before {@link #paint}). */
	public void setPointer(int x, int y) {
		this.pointerX = x;
		this.pointerY = y;
	}

	/** Runs the action of the topmost clickable node under (x, y). Returns whether one was hit. */
	public boolean click(int x, int y) {
		Node hit = hitTest(root, x, y);
		if (hit == null) {
			return false;
		}
		hit.onClick.run();
		return true;
	}

	private static boolean contains(Node node, int x, int y) {
		return x >= node.x && y >= node.y && x < node.x + node.w && y < node.y + node.h;
	}

	private static Node hitTest(Node node, int x, int y) {
		if (!contains(node, x, y)) {
			return null;
		}
		for (int i = node.children.size() - 1; i >= 0; i--) {
			Node hit = hitTest(node.children.get(i), x, y);
			if (hit != null) {
				return hit;
			}
		}
		return node.onClick != null ? node : null;
	}

	/** Lays out (when needed) with the root's top-left at (x, y), using its preferred size, and paints. */
	public void paint(Canvas canvas, int x, int y) {
		if (layoutDirty || x != lastX || y != lastY) {
			measure(root, canvas);
			arrange(root, x, y, root.prefW, root.prefH);
			layoutDirty = false;
			lastX = x;
			lastY = y;
		}
		draw(root, canvas);
	}

	public int preferredWidth(Canvas canvas) {
		measure(root, canvas);
		return root.prefW;
	}

	public int preferredHeight(Canvas canvas) {
		measure(root, canvas);
		return root.prefH;
	}

	// ---- layout ----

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
				boolean row = isRow(node);
				for (Node child : node.children) {
					measure(child, canvas);
					main += row ? child.prefW : child.prefH;
					cross = Math.max(cross, row ? child.prefH : child.prefW);
				}
				if (!node.children.isEmpty()) {
					main += node.style.gap * (node.children.size() - 1);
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
		if (node.kind != Node.Kind.BOX || node.children.isEmpty()) {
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

		int used = s.gap * (node.children.size() - 1);
		int totalGrow = 0;
		for (Node child : node.children) {
			used += row ? child.prefW : child.prefH;
			totalGrow += child.style.grow;
		}
		int free = Math.max(0, mainSize - used);
		int freeLeft = free;
		int growLeft = totalGrow;

		int cursor = row ? innerX : innerY;
		for (Node child : node.children) {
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

	// ---- painting ----

	private void draw(Node node, Canvas canvas) {
		int x0 = node.x;
		int y0 = node.y;
		int x1 = x0 + node.w;
		int y1 = y0 + node.h;
		if (node.background != null) {
			int bg = node.background.get();
			if (node.onClick != null && contains(node, pointerX, pointerY)) {
				bg = Colors.scale(bg, 1.3F);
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
					draw(child, canvas);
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
	}
}
