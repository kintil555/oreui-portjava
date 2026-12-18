package io.github.kintil555.oreui.client;

/** Launch flag: pass {@code -Doreui.enabled=false} to fall back to the vanilla inventory. */
public final class OreUiConfig {
	private OreUiConfig() {}

	public static boolean enabled() {
		return Boolean.parseBoolean(System.getProperty("oreui.enabled", "true"));
	}
}
