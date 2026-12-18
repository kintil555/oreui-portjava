package io.github.kintil555.oreui.core;

/** Minimal 2D drawing surface. The game binding implements it on top of the vanilla GUI renderer. */
public interface Canvas {
	/** Fills the rectangle [x0, x1) x [y0, y1) with an ARGB color. */
	void fill(int x0, int y0, int x1, int y1, int argb);

	void text(String text, int x, int y, int argb, boolean shadow);

	int textWidth(String text);

	int lineHeight();

	/** Draws the 16x16 icon registered under {@code name} with its top-left at (x, y). */
	void icon(String name, int x, int y);

	default void outline(int x, int y, int w, int h, int argb) {
		fill(x, y, x + w, y + 1, argb);
		fill(x, y + h - 1, x + w, y + h, argb);
		fill(x, y + 1, x + 1, y + h - 1, argb);
		fill(x + w - 1, y + 1, x + w, y + h - 1, argb);
	}
}
