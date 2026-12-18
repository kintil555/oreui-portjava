package io.github.kintil555.oreui.mixin;

import io.github.kintil555.oreui.client.OreStyle;
import io.github.kintil555.oreui.client.OreUiConfig;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(HeaderAndFooterLayout.class)
public abstract class HeaderAndFooterLayoutMixin {
	/** The Ore UI title bar is light, so the screen title is drawn dark. */
	@ModifyVariable(method = "addTitleHeader", at = @At("HEAD"), argsOnly = true)
	private Component oreui$darkTitle(Component title) {
		return OreUiConfig.enabled() ? title.copy().withStyle(s -> s.withColor(OreStyle.TEXT_DARK)) : title;
	}
}
