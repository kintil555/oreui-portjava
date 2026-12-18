package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreButtons;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Checkbox.class)
public abstract class CheckboxMixin {
	@Redirect(method = "extractContents", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
	private void oreui$box(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h, int color) {
		if (!OreUiConfig.enabled()) {
			graphics.blitSprite(pipeline, sprite, x, y, w, h, color);
			return;
		}
		Checkbox self = (Checkbox) (Object) this;
		OreButtons.checkbox(graphics, x, y, w, self.selected(), self.isHighlighted());
	}
}
