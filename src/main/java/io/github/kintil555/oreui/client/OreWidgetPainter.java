package io.github.kintil555.oreui.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws Ore UI styled buttons, slider tracks and handles with plain fills (no textures). */
public final class OreWidgetPainter {
	private static final int BTN = 0xFF6D6E70;
	private static final int BTN_HOVER = 0xFF8A8B8D;
	private static final int BTN_OFF = 0xFF3A3B3C;
	private static final int EDGE_LIGHT = 0xFFA9AAAC;
	private static final int EDGE_DARK = 0xFF48494A;
	private static final int GREEN = 0xFF3C8527;
	private static final int GREEN_HOVER = 0xFF52A535;

	private OreWidgetPainter() {}

	public static void button(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean active, boolean highlighted) {
		int base = !active ? BTN_OFF : highlighted ? BTN_HOVER : BTN;
		g.fill(x, y, x + w, y + h, OreTheme.BORDER);
		g.fill(x + 1, y + 1, x + w - 1, y + h - 1, base);
		if (active) {
			g.fill(x + 1, y + 1, x + w - 1, y + 2, EDGE_LIGHT);
			g.fill(x + 1, y + 2, x + 2, y + h - 1, EDGE_LIGHT);
			g.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, EDGE_DARK);
			g.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, EDGE_DARK);
		}
	}

	public static void sliderTrack(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean active) {
		g.fill(x, y, x + w, y + h, OreTheme.BORDER);
		g.fill(x + 1, y + 1, x + w - 1, y + h - 1, active ? OreTheme.INSET : BTN_OFF);
		g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, OreTheme.INSET_LIGHT);
	}

	public static void sliderHandle(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean active, boolean highlighted) {
		int base = !active ? BTN_OFF : highlighted ? GREEN_HOVER : GREEN;
		g.fill(x, y, x + w, y + h, OreTheme.BORDER);
		g.fill(x + 1, y + 1, x + w - 1, y + h - 1, base);
		if (active) {
			g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x55FFFFFF);
		}
	}

	/** Solid Ore UI panel used instead of the dirt/stone menu texture. */
	public static void menuBackground(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, OreTheme.PANEL_LO);
	}
}
