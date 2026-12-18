package io.github.kintil555.oreui.client;

import io.github.kintil555.oreui.core.Facet;
import io.github.kintil555.oreui.core.Facets;
import io.github.kintil555.oreui.core.Node;
import io.github.kintil555.oreui.core.Scheduler;
import io.github.kintil555.oreui.core.Style;
import io.github.kintil555.oreui.core.UiRoot;
import io.github.kintil555.oreui.core.WritableFacet;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

/**
 * Survival inventory drawn in the Ore UI style. It extends {@link InventoryScreen} so all slot,
 * recipe book and input logic stays vanilla; only the visuals change. A facet-driven stats card is
 * laid out by the Ore UI port beside the panel.
 */
public class OreInventoryScreen extends InventoryScreen {
	private static final int CARD_WIDTH = 88;
	private static final int CARD_GAP = 4;
	private static final int BAR_HEIGHT = 7;

	/** Remembered for the session, like a collapsed section in Ore UI. */
	private static boolean statsExpanded = true;

	private final Player owner;
	private final WritableFacet<Integer> health = Facets.create(0);
	private final WritableFacet<Integer> maxHealth = Facets.create(20);
	private final WritableFacet<Integer> food = Facets.create(0);
	private final WritableFacet<Integer> armor = Facets.create(0);
	private final WritableFacet<Integer> level = Facets.create(0);
	private final WritableFacet<Integer> xpPercent = Facets.create(0);
	private final WritableFacet<Boolean> expanded = Facets.create(statsExpanded);
	private final UiRoot statsCard;
	private boolean cardVisible;

	public OreInventoryScreen(Player player) {
		super(player);
		this.owner = player;
		this.statsCard = new UiRoot(buildStatsCard());
		this.statsCard.setClickSound(() -> AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager()));
		updateStats();
	}

	private static String tr(String key) {
		return Component.translatable(key).getString();
	}

	private Node buildStatsCard() {
		Facet<String> healthText = Facets.combine(health, maxHealth, (h, m) -> h + "/" + m);
		Facet<Integer> healthPercent = Facets.combine(health, maxHealth, (h, m) -> m <= 0 ? 0 : h * 100 / m);
		Facet<String> foodText = food.map(v -> v + "/20");
		Facet<Integer> foodPercent = food.map(v -> v * 5);
		Node header = Node.box().style(s -> s.row().gap(4).align(Style.Align.CENTER)).add(
			Node.button(Node.text(expanded.map(open -> open ? "v" : ">")).color(OreTheme.TEXT), OreTheme.PANEL_HI, this::toggleStats)
				.style(s -> s.width(20))
				.tooltip(expanded.map(open -> tr(open ? "oreui_port.tooltip.collapse" : "oreui_port.tooltip.expand"))),
			Node.icon(healthPercent.map(p -> p >= 50 ? "status-good" : "status-bad")).tooltip(healthText),
			Node.spacer(),
			Node.button(Node.icon("settings"), OreTheme.PANEL_HI, this::openOptions)
				.tooltip(tr("oreui_port.tooltip.options")));
		Node body = Node.box().style(s -> s.column().gap(3)).visible(expanded).add(
			Node.text(owner.getName().getString()).color(OreTheme.TEXT),
			row(tr("oreui_port.stat.health"), healthText),
			bar(healthPercent, OreTheme.RED),
			row(tr("oreui_port.stat.food"), foodText),
			bar(foodPercent, OreTheme.ORANGE),
			row(tr("oreui_port.stat.armor"), armor.map(String::valueOf)),
			row(tr("oreui_port.stat.level"), level.map(String::valueOf)),
			bar(xpPercent, OreTheme.GREEN));
		return Node.box()
			.style(s -> s.column().padding(6).gap(4).width(CARD_WIDTH).bevel(true))
			.background(OreTheme.PANEL)
			.border(OreTheme.BORDER)
			.add(header, body);
	}

	private void toggleStats() {
		expanded.update(open -> !open);
		statsExpanded = expanded.get();
	}

	private void openOptions() {
		this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options));
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (cardVisible && event.button() == 0 && statsCard.mouseDown((int) event.x(), (int) event.y())) {
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		if (event.button() == 0 && statsCard.mouseUp((int) event.x(), (int) event.y())) {
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		if (cardVisible) {
			graphics.nextStratum();
			statsCard.paintOverlay(new VanillaCanvas(graphics, this.font));
		}
	}

	private static Node row(String label, Facet<String> value) {
		return Node.box().style(s -> s.row().gap(4)).add(
			Node.text(label).color(OreTheme.TEXT_DIM),
			Node.spacer(),
			Node.text(value).color(OreTheme.TEXT));
	}

	private static Node bar(Facet<Integer> percent, int fillColor) {
		return Node.bar(percent, fillColor)
			.style(s -> s.height(BAR_HEIGHT))
			.background(OreTheme.INSET)
			.border(OreTheme.BORDER);
	}

	private void updateStats() {
		Scheduler.batch(() -> {
			health.set(Math.round(owner.getHealth()));
			maxHealth.set(Math.round(owner.getMaxHealth()));
			food.set(owner.getFoodData().getFoodLevel());
			armor.set(owner.getArmorValue());
			level.set(owner.experienceLevel);
			xpPercent.set(Math.round(owner.experienceProgress * 100.0F));
		});
	}

	@Override
	public void containerTick() {
		super.containerTick();
		updateStats();
	}

	@Override
	public void removed() {
		statsCard.close();
		super.removed();
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, OreTheme.TEXT_DIM, false);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		// Vanilla dims the world and draws its texture first; our opaque panel goes on a later stratum.
		super.extractBackground(graphics);
		graphics.nextStratum();
		paintPanel(graphics);
		cardVisible = this.leftPos + this.imageWidth + CARD_GAP + CARD_WIDTH <= this.width;
		if (cardVisible) {
			statsCard.setPointer(graphics.mouseX(), graphics.mouseY());
			statsCard.setBounds(this.width, this.height);
			statsCard.paint(new VanillaCanvas(graphics, this.font), this.leftPos + this.imageWidth + CARD_GAP, this.topPos);
		}
	}

	private void paintPanel(final GuiGraphicsExtractor graphics) {
		int x = this.leftPos;
		int y = this.topPos;
		int w = this.imageWidth;
		int h = this.imageHeight;
		graphics.fill(x, y, x + w, y + h, OreTheme.BORDER);
		graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, OreTheme.PANEL);
		graphics.fill(x + 1, y + 1, x + w - 1, y + 2, OreTheme.PANEL_HI);
		graphics.fill(x + 1, y + 2, x + 2, y + h - 1, OreTheme.PANEL_HI);
		graphics.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, OreTheme.PANEL_LO);
		graphics.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, OreTheme.PANEL_LO);

		paintWell(graphics, x + 25, y + 7, 52, 72);
		for (Slot slot : this.menu.slots) {
			if (slot.isActive()) {
				paintWell(graphics, x + slot.x - 1, y + slot.y - 1, 18, 18);
			}
		}
		EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, x + 26, y + 8, x + 75, y + 78, 30.0F, 0.0625F, this.minecraft.player);
	}

	/** Inset rectangle: dark top-left edge, light bottom-right edge, dark interior. */
	private static void paintWell(final GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		graphics.fill(x, y, x + w, y + h, OreTheme.INSET_LIGHT);
		graphics.fill(x, y, x + w - 1, y + h - 1, OreTheme.INSET_DARK);
		graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, OreTheme.INSET);
	}
}
