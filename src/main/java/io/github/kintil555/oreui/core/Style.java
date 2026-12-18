package io.github.kintil555.oreui.core;

/** Subset of flexbox used by the layout engine. Defaults: column, stretch, auto size, no padding. */
public final class Style {
	public enum Direction { ROW, COLUMN }

	public enum Align { START, CENTER, END, STRETCH }

	Direction direction = Direction.COLUMN;
	Align align = Align.STRETCH;
	int gap;
	int padLeft, padTop, padRight, padBottom;
	int width = -1;
	int height = -1;
	int grow;
	boolean bevel;

	public Style direction(Direction value) { this.direction = value; return this; }
	public Style row() { return direction(Direction.ROW); }
	public Style column() { return direction(Direction.COLUMN); }
	public Style align(Align value) { this.align = value; return this; }
	public Style gap(int value) { this.gap = value; return this; }
	public Style padding(int all) { return padding(all, all, all, all); }
	public Style padding(int horizontal, int vertical) { return padding(horizontal, vertical, horizontal, vertical); }

	public Style padding(int left, int top, int right, int bottom) {
		this.padLeft = left;
		this.padTop = top;
		this.padRight = right;
		this.padBottom = bottom;
		return this;
	}

	public Style width(int value) { this.width = value; return this; }
	public Style height(int value) { this.height = value; return this; }
	public Style size(int w, int h) { return width(w).height(h); }

	/** Share of the free space along the parent's main axis (like {@code flex-grow}). */
	public Style grow(int value) { this.grow = value; return this; }

	/** Draws a light top-left and dark bottom-right edge, as Ore UI panels do. */
	public Style bevel(boolean value) { this.bevel = value; return this; }
}
