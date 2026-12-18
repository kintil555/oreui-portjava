package io.github.kintil555.oreui.core;

import java.util.ArrayList;
import java.util.List;

/**
 * A retained UI element. This replaces the DOM elements that Ore UI's {@code dom-fiber} creates:
 * properties are facets, so the tree reacts to game state without a browser engine.
 */
public final class Node {
	public enum Kind { BOX, TEXT, BAR, ICON }

	final Kind kind;
	final Style style = new Style();
	final List<Node> children = new ArrayList<>();
	Facet<String> text = Facets.constant("");
	Facet<Integer> color = Facets.constant(0xFFFFFFFF);
	Facet<Integer> background;
	Facet<Integer> border;
	Facet<Integer> percent = Facets.constant(0);

	/** Edge length of every icon, in GUI pixels. */
	public static final int ICON_SIZE = 16;

	Runnable onClick;
	Facet<Boolean> visible;
	Facet<String> tooltip;
	float hover;

	// Computed by UiRoot.
	int x, y, w, h;
	int prefW, prefH;

	private Node(Kind kind) {
		this.kind = kind;
	}

	public static Node box() {
		return new Node(Kind.BOX);
	}

	public static Node text(String text) {
		return text(Facets.constant(text));
	}

	public static Node text(Facet<String> text) {
		Node node = new Node(Kind.TEXT);
		node.text = text;
		return node;
	}

	/** A horizontal progress bar. {@code percent} is clamped to 0..100; the fill uses {@link #color}. */
	public static Node bar(Facet<Integer> percent, int fillArgb) {
		Node node = new Node(Kind.BAR);
		node.percent = percent;
		node.color = Facets.constant(fillArgb);
		return node;
	}

	/** A fixed 16x16 icon; the facet holds the icon name, so it can change with game state. */
	public static Node icon(Facet<String> name) {
		Node node = new Node(Kind.ICON);
		node.text = name;
		node.style.size(ICON_SIZE, ICON_SIZE);
		return node;
	}

	public static Node icon(String name) {
		return icon(Facets.constant(name));
	}

	/** A padded, beveled box that runs {@code action} when clicked and lightens on hover. */
	public static Node button(Node content, int backgroundArgb, Runnable action) {
		Node node = box().add(content);
		node.style.padding(2).bevel(true).align(Style.Align.CENTER);
		node.background = Facets.constant(backgroundArgb);
		node.onClick = action;
		return node;
	}

	/** A flexible empty box that absorbs free space (like {@code flex: 1}). */
	public static Node spacer() {
		Node node = box();
		node.style.grow(1);
		return node;
	}

	public Node style(java.util.function.Consumer<Style> configure) {
		configure.accept(style);
		return this;
	}

	public Node add(Node... nodes) {
		if (kind != Kind.BOX) {
			throw new IllegalStateException("Only BOX nodes can have children");
		}
		children.addAll(List.of(nodes));
		return this;
	}

	/** Hidden nodes take no space, are not painted and cannot be hit. */
	public Node visible(Facet<Boolean> value) { this.visible = value; return this; }

	/** Text shown in a tooltip after the pointer rests on this node. */
	public Node tooltip(String value) { return tooltip(Facets.constant(value)); }
	public Node tooltip(Facet<String> value) { this.tooltip = value; return this; }

	public Node color(int argb) { return color(Facets.constant(argb)); }
	public Node color(Facet<Integer> value) { this.color = value; return this; }
	public Node background(int argb) { return background(Facets.constant(argb)); }
	public Node background(Facet<Integer> value) { this.background = value; return this; }
	public Node border(int argb) { return border(Facets.constant(argb)); }
	public Node border(Facet<Integer> value) { this.border = value; return this; }

	public int x() { return x; }
	public int y() { return y; }
	public int width() { return w; }
	public int height() { return h; }
	public List<Node> children() { return List.copyOf(children); }
}
