package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreButtons;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TooltipRenderUtil.class)
public abstract class TooltipRenderUtilMixin {
	/** Default tooltips get a flat Ore UI box; tooltips with a custom style keep their own sprites. */
	@Inject(method = "extractTooltipBackground", at = @At("HEAD"), cancellable = true)
	private static void oreui$tooltip(GuiGraphicsExtractor graphics, int x, int y, int w, int h, @Nullable Identifier style, CallbackInfo ci) {
		if (OreUiConfig.enabled() && style == null) {
			OreButtons.tooltipBox(graphics, x, y, w, h);
			ci.cancel();
		}
	}
}
