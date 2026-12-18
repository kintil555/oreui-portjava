package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreStyle;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
	/** Text field border and fill become an Ore UI well; a white outline marks the focused field. */
	@Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void oreui$field(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h) {
		if (!OreUiConfig.enabled()) {
			graphics.blitSprite(pipeline, sprite, x, y, w, h);
			return;
		}
		AbstractWidget self = (AbstractWidget) (Object) this;
		OreStyle.well(graphics, x, y, w, h, self.isFocused());
	}
}
