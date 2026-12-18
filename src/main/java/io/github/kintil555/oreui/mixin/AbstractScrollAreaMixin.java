package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreButtons;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractScrollArea.class)
public abstract class AbstractScrollAreaMixin {
	@Shadow
	protected abstract boolean scrollable();

	@Shadow
	protected abstract int scrollerHeight();

	@Shadow
	protected abstract int scrollBarX();

	@Shadow
	public abstract int scrollBarY();

	@Shadow
	public abstract int scrollbarWidth();

	/** Ore UI scrollbar: sunken track with a light thumb. */
	@Inject(method = "extractScrollbar", at = @At("HEAD"), cancellable = true)
	private void oreui$scrollbar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (!OreUiConfig.enabled()) {
			return;
		}
		if (this.scrollable()) {
			AbstractWidget self = (AbstractWidget) (Object) this;
			OreButtons.scrollbar(graphics, this.scrollBarX(), self.getY(), this.scrollbarWidth(), self.getHeight(),
				this.scrollBarY(), this.scrollerHeight());
		}
		ci.cancel();
	}
}
