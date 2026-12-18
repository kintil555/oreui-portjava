package io.github.kintil555.oreui;

import io.github.kintil555.oreui.client.OreUiConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OreUiClient implements ClientModInitializer {
	public static final String MOD_ID = "oreui_port";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.info("Ore UI port loaded (inventory replacement {})", OreUiConfig.enabled() ? "enabled" : "disabled");
	}
}
