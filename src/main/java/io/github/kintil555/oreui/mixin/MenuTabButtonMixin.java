package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreButtons;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.TabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.components.tabs.MenuTabBar$MenuTabButton")
public abstract class MenuTabButtonMixin {
	@Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
	private void oreui$tab(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (OreUiConfig.enabled()) {
			OreButtons.tab(graphics, (AbstractWidget) (Object) this, ((TabButton) (Object) this).isSelected());
			ci.cancel();
		}
	}
}
