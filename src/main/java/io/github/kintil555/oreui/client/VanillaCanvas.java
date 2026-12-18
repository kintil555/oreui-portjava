package io.github.kintil555.oreui.client;

import io.github.kintil555.oreui.core.Canvas;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Adapts the vanilla GUI renderer to the engine-independent {@link Canvas}. */
public final class VanillaCanvas implements Canvas {
	private final GuiGraphicsExtractor graphics;
	private final Font font;

	public VanillaCanvas(GuiGraphicsExtractor graphics, Font font) {
		this.graphics = graphics;
		this.font = font;
	}

	@Override
	public void fill(int x0, int y0, int x1, int y1, int argb) {
		graphics.fill(x0, y0, x1, y1, argb);
	}

	@Override
	public void text(String text, int x, int y, int argb, boolean shadow) {
		graphics.text(font, text, x, y, argb, shadow);
	}

	@Override
	public int textWidth(String text) {
		return font.width(text);
	}

	@Override
	public int lineHeight() {
		return font.lineHeight;
	}
}
