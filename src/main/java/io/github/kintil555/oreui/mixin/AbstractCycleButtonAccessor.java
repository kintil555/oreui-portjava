package io.github.kintil555.oreui.mixin;

import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractCycleButton.class)
public interface AbstractCycleButtonAccessor {
	@Accessor("name")
	Component oreui$name();

	@Accessor("value")
	Object oreui$value();
}
