package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreButtons;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin {
	/**
	 * Draws the Ore UI button variant (primary, destructive, secondary, dark icon); on/off cycle
	 * buttons become a labelled switch row. Vanilla's own sprite and label are skipped.
	 */
	@Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
	private void oreui$button(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (!OreUiConfig.enabled()) {
			return;
		}
		AbstractWidget self = (AbstractWidget) (Object) this;
		if ((Object) this instanceof AbstractCycleButtonAccessor accessor && accessor.oreui$value() instanceof Boolean on) {
			OreButtons.toggleRow(graphics, self, accessor.oreui$name(), on);
		} else {
			OreButtons.button(graphics, self, OreButtons.isIconButton(this));
		}
		ci.cancel();
	}

	@Inject(method = "extractDefaultLabel", at = @At("HEAD"), cancellable = true)
	private void oreui$label(ActiveTextCollector output, CallbackInfo ci) {
		if (OreUiConfig.enabled() && !OreButtons.isIconButton(this)) {
			ci.cancel();
		}
	}
}
