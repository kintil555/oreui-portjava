package io.github.kintil555.oreui.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Draws vanilla buttons and sliders in the Ore UI style. */
public final class OreButtons {
	private OreButtons() {}

	private static boolean isDone(AbstractWidget w) {
		return w.getMessage().getContents() instanceof TranslatableContents t && "gui.done".equals(t.getKey());
	}

	public static void button(GuiGraphicsExtractor g, AbstractWidget w, boolean iconButton) {
		OreStyle.Tone tone = !w.active || iconButton ? OreStyle.Tone.DARK : isDone(w) ? OreStyle.Tone.PRIMARY : OreStyle.Tone.SECONDARY;
		int sink = OreStyle.button(g, tone, w.getX(), w.getY(), w.getWidth(), w.getHeight(), w.isHighlighted() && w.active, false);
		if (iconButton) {
			return;
		}
		var font = Minecraft.getInstance().font;
		int color = w.active ? tone.textColor() : OreStyle.TEXT_DISABLED;
		int tx = w.getX() + (w.getWidth() - font.width(w.getMessage())) / 2;
		int ty = w.getY() + (w.getHeight() - OreStyle.LIP - 8) / 2 + sink;
		g.text(font, w.getMessage(), tx, ty, color, false);
	}

	public static boolean isIconButton(Object widget) {
		return widget instanceof SpriteIconButton;
	}

	public static void slider(GuiGraphicsExtractor g, AbstractWidget w, double ratio) {
		boolean hot = w.isHighlighted() && w.active;
		OreStyle.slider(g, w.getX(), w.getY(), w.getWidth(), w.getHeight(), ratio, 8, hot, false);
		var font = Minecraft.getInstance().font;
		g.centeredText(font, w.getMessage(), w.getX() + w.getWidth() / 2, w.getY(), w.active ? OreStyle.TEXT : OreStyle.TEXT_DISABLED);
	}
}
