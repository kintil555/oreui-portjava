package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreUiConfig;
import io.github.kintil555.oreui.client.OreWidgetPainter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractSliderButton.class)
public abstract class AbstractSliderButtonMixin {
	/** Track and handle are the two blitSprite calls; the handle is the 8px-wide one. */
	@Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
	private void oreui$slider(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h, int color) {
		if (!OreUiConfig.enabled()) {
			graphics.blitSprite(pipeline, sprite, x, y, w, h, color);
			return;
		}
		AbstractWidget self = (AbstractWidget) (Object) this;
		if (w == 8 && self.getWidth() != 8) {
			OreWidgetPainter.sliderHandle(graphics, x, y, w, h, self.active, self.isHighlighted());
		} else {
			OreWidgetPainter.sliderTrack(graphics, x, y, w, h, self.active);
		}
	}
}
