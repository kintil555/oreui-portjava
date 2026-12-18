package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreUiConfig;
import io.github.kintil555.oreui.client.OreWidgetPainter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	/** Solid Ore UI panel instead of the dirt/stone menu background (options, pause, lists). */
	@Inject(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIII)V", at = @At("HEAD"), cancellable = true)
	private void oreui$menuBackground(GuiGraphicsExtractor graphics, int x, int y, int w, int h, CallbackInfo ci) {
		if (OreUiConfig.enabled()) {
			OreWidgetPainter.menuBackground(graphics, x, y, w, h);
			ci.cancel();
		}
	}

	/** Darkens the title screen panorama like Bedrock's menu backdrop. */
	@Inject(method = "extractPanorama", at = @At("TAIL"))
	private void oreui$dimPanorama(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (OreUiConfig.enabled() && (Object) this instanceof TitleScreen) {
			Screen self = (Screen) (Object) this;
			graphics.fillGradient(0, 0, self.width, self.height, 0x66000000, 0xB0000000);
		}
	}
}
