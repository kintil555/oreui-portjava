package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreUiConfig;
import io.github.kintil555.oreui.client.OreWidgetPainter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin {
	/** Replaces the vanilla button sprite with the Ore UI button; the label is still drawn by vanilla. */
	@Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
	private void oreui$button(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (!OreUiConfig.enabled()) {
			return;
		}
		AbstractWidget w = (AbstractWidget) (Object) this;
		OreWidgetPainter.button(graphics, w.getX(), w.getY(), w.getWidth(), w.getHeight(), w.active, w.isHighlighted());
		ci.cancel();
	}
}
