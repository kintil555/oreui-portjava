package io.github.kintil555.oreui.core;

public final class Colors {
	private Colors() {}

	/** Multiplies the RGB channels by {@code factor} (clamped), keeping alpha. */
	public static int scale(int argb, float factor) {
		int a = argb >>> 24;
		int r = clamp((int) (((argb >> 16) & 0xFF) * factor));
		int g = clamp((int) (((argb >> 8) & 0xFF) * factor));
		int b = clamp((int) ((argb & 0xFF) * factor));
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	private static int clamp(int channel) {
		return Math.max(0, Math.min(255, channel));
	}
}
