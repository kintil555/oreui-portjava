package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreButtons;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSliderButton.class)
public abstract class AbstractSliderButtonMixin {
	@Shadow
	protected double value;

	/** Ore UI slider: label on top, track and handle underneath. Input handling stays vanilla. */
	@Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
	private void oreui$slider(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (OreUiConfig.enabled()) {
			OreButtons.slider(graphics, (AbstractWidget) (Object) this, Math.clamp(this.value, 0.0, 1.0));
			ci.cancel();
		}
	}
}
