package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreStyle;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListMixin {
	/** Sunken Ore UI well instead of the textured list background. */
	@Inject(method = "extractListBackground", at = @At("HEAD"), cancellable = true)
	private void oreui$listBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (OreUiConfig.enabled()) {
			AbstractSelectionList<?> self = (AbstractSelectionList<?>) (Object) this;
			graphics.fill(self.getX(), self.getY(), self.getRight(), self.getBottom(), OreStyle.LIST_BG);
			ci.cancel();
		}
	}
}
