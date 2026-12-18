package io.github.kintil555.oreui.client;

import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Draws vanilla widgets in the Ore UI style, picking the button variant from the button's label. */
public final class OreButtons {
	/** Affirmative actions: green primary button. */
	private static final Set<String> PRIMARY = Set.of(
		"gui.done", "gui.yes", "gui.proceed", "gui.continue", "menu.returnToGame", "menu.singleplayer",
		"selectWorld.select", "selectWorld.create", "selectWorld.edit.save", "selectServer.select",
		"addServer.add", "selectWorld.recreate");
	/** Destructive actions: red button. */
	private static final Set<String> DESTRUCTIVE = Set.of(
		"selectWorld.delete", "selectServer.delete", "menu.disconnect", "menu.quit", "selectWorld.deleteButton");

	private OreButtons() {}

	private static String key(AbstractWidget w) {
		return w.getMessage().getContents() instanceof TranslatableContents t ? t.getKey() : "";
	}

	public static OreStyle.Tone toneOf(AbstractWidget w, boolean iconButton) {
		if (!w.active || iconButton) {
			return OreStyle.Tone.DARK;
		}
		String key = key(w);
		if (DESTRUCTIVE.contains(key)) {
			return OreStyle.Tone.DESTRUCTIVE;
		}
		return PRIMARY.contains(key) ? OreStyle.Tone.PRIMARY : OreStyle.Tone.SECONDARY;
	}

	public static void button(GuiGraphicsExtractor g, AbstractWidget w, boolean iconButton) {
		OreStyle.Tone tone = toneOf(w, iconButton);
		boolean hot = w.isHighlighted() && w.active;
		int sink = OreStyle.button(g, tone, w.getX(), w.getY(), w.getWidth(), w.getHeight(), hot, false);
		if (w.isFocused() && w.active) {
			g.outline(w.getX(), w.getY(), w.getWidth(), w.getHeight(), OreStyle.TEXT);
		}
		if (!iconButton) {
			label(g, w, tone, sink);
		}
	}

	private static void label(GuiGraphicsExtractor g, AbstractWidget w, OreStyle.Tone tone, int sink) {
		var font = Minecraft.getInstance().font;
		int color = w.active ? tone.textColor() : OreStyle.TEXT_DISABLED;
		int tx = w.getX() + (w.getWidth() - font.width(w.getMessage())) / 2;
		int ty = w.getY() + (w.getHeight() - OreStyle.LIP - 8) / 2 + sink;
		g.text(font, w.getMessage(), tx, ty, color, false);
	}

	public static boolean isIconButton(Object widget) {
		return widget instanceof SpriteIconButton;
	}

	/** On/off cycle button drawn as a labelled row with an Ore UI switch. */
	public static void toggleRow(GuiGraphicsExtractor g, AbstractWidget w, net.minecraft.network.chat.Component name, boolean on) {
		boolean hot = w.isHighlighted() && w.active;
		OreStyle.well(g, w.getX(), w.getY(), w.getWidth(), w.getHeight(), hot || w.isFocused());
		var font = Minecraft.getInstance().font;
		g.text(font, name, w.getX() + 7, w.getY() + (w.getHeight() - 8) / 2, w.active ? OreStyle.TEXT : OreStyle.TEXT_DISABLED, false);
		OreStyle.toggle(g, w.getX() + w.getWidth() - 34, w.getY() + (w.getHeight() - 16) / 2, on, hot);
	}

	public static void slider(GuiGraphicsExtractor g, AbstractWidget w, double ratio) {
		boolean hot = w.isHighlighted() && w.active;
		OreStyle.slider(g, w.getX(), w.getY(), w.getWidth(), w.getHeight(), ratio, 8, hot, false);
		var font = Minecraft.getInstance().font;
		g.centeredText(font, w.getMessage(), w.getX() + w.getWidth() / 2, w.getY(), w.active ? OreStyle.TEXT : OreStyle.TEXT_DISABLED);
	}

	/** Square Ore UI checkbox: sunken well, green face and a white tick when selected. */
	public static void checkbox(GuiGraphicsExtractor g, int x, int y, int size, boolean selected, boolean hot) {
		OreStyle.well(g, x, y, size, size, hot);
		if (selected) {
			OreStyle.button(g, OreStyle.Tone.PRIMARY, x + 2, y + 2, size - 4, size - 4, hot, false);
			int x0 = x + size / 2 - 4;
			int y0 = y + size / 2;
			for (int i = 0; i < 3; i++) {
				g.fill(x0 + i, y0 + i - 1, x0 + i + 2, y0 + i + 1, OreStyle.TEXT);
			}
			for (int i = 0; i < 6; i++) {
				g.fill(x0 + 2 + i, y0 + 1 - i, x0 + 4 + i, y0 + 3 - i, OreStyle.TEXT);
			}
		}
	}

	/** Tab: the selected tab is light and sunken, the others are dark and raised. */
	public static void tab(GuiGraphicsExtractor g, AbstractWidget w, boolean selected) {
		OreStyle.Tone tone = selected ? OreStyle.Tone.SECONDARY : OreStyle.Tone.DARK;
		int sink = OreStyle.button(g, tone, w.getX(), w.getY(), w.getWidth(), w.getHeight(), w.isHighlighted() && !selected, selected);
		var font = Minecraft.getInstance().font;
		int tx = w.getX() + (w.getWidth() - font.width(w.getMessage())) / 2;
		int ty = w.getY() + (w.getHeight() - OreStyle.LIP - 8) / 2 + sink;
		g.text(font, w.getMessage(), tx, ty, w.active ? tone.textColor() : OreStyle.TEXT_DISABLED, false);
	}

	public static void tooltipBox(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x - 4, y - 4, x + w + 4, y + h + 4, 0xFF1E1E1F);
		g.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF48494A);
		g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF313233);
	}

	public static void scrollbar(GuiGraphicsExtractor g, int x, int y, int w, int h, int thumbY, int thumbH) {
		OreStyle.well(g, x, y, w, h, false);
		g.fill(x + 1, thumbY, x + w - 1, thumbY + thumbH, 0xFFD0D1D4);
		g.fill(x + 1, thumbY + thumbH - 1, x + w - 1, thumbY + thumbH, 0xFF8C8D90);
	}
}
