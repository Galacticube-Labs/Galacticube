package ru.galacticube.client.render.weather;

public final class VenusAcidRainClientState {
	private VenusAcidRainClientState() {}

	private static float intensity;

	public static void setIntensity(float v) {
		intensity = Math.max(0.0f, Math.min(1.0f, v));
	}

	public static float getIntensity() {
		return intensity;
	}
}
