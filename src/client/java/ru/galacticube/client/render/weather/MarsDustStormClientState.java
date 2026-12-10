package ru.galacticube.client.render.weather;

public final class MarsDustStormClientState {
	private MarsDustStormClientState() {}

	private static volatile float intensity = 0.0f;

	public static float getIntensity() {
		return intensity;
	}

	public static void setIntensity(float v) {
		if (v < 0) v = 0;
		if (v > 1) v = 1;
		intensity = v;
	}
}

