package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreStyle;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	/** Ore UI window: dark body, plus a light title bar when the screen has a title header. */
	@Inject(method = "extractMenuBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIII)V", at = @At("HEAD"), cancellable = true)
	private void oreui$menuBackground(GuiGraphicsExtractor graphics, int x, int y, int w, int h, CallbackInfo ci) {
		if (!OreUiConfig.enabled()) {
			return;
		}
		Screen self = (Screen) (Object) this;
		boolean titled = self.children().stream()
			.anyMatch(c -> c instanceof StringWidget s && s.getY() < OreStyle.TITLE_BAR && s.getBottom() <= OreStyle.TITLE_BAR);
		if (titled && x == 0 && y == 0) {
			OreStyle.panel(graphics, x, y, w, h, OreStyle.TITLE_BAR - 1);
		} else {
			graphics.fill(x, y, x + w, y + h, 0xFF313233);
		}
		ci.cancel();
	}

	/** Darkens the title screen panorama like Bedrock's menu backdrop. */
	@Inject(method = "extractPanorama", at = @At("TAIL"))
	private void oreui$dimPanorama(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (OreUiConfig.enabled() && (Object) this instanceof TitleScreen) {
			Screen self = (Screen) (Object) this;
			graphics.fillGradient(0, 0, self.width, self.height, 0x66000000, 0xB0000000);
		}
	}

	/** Replaces the textured list separators with thin dark Ore UI lines. */
	@Inject(method = "extractListSeparators(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIIZ)V", at = @At("HEAD"), cancellable = true)
	private static void oreui$separators(GuiGraphicsExtractor graphics, int left, int top, int bottom, int width, int sepH, boolean inWorld, CallbackInfo ci) {
		if (OreUiConfig.enabled()) {
			graphics.fill(left, top - 1, left + width, top, 0xFF1E1E1F);
			graphics.fill(left, bottom, left + width, bottom + 1, 0xFF1E1E1F);
			ci.cancel();
		}
	}
}
