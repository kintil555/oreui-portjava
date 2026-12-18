package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreInventoryScreen;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public abstract class GuiMixin {
	/**
	 * Swaps the vanilla survival inventory for the Ore UI one. The exact-class check means the
	 * replacement (a subclass) is never swapped again, and other InventoryScreen subclasses are left alone.
	 */
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen oreui$replaceInventoryScreen(Screen screen) {
		if (screen != null && screen.getClass() == InventoryScreen.class && OreUiConfig.enabled()) {
			LocalPlayer player = Minecraft.getInstance().player;
			if (player != null) {
				return new OreInventoryScreen(player);
			}
		}
		return screen;
	}
}
