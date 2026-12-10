package ru.galacticube.client.render.weather;

public final class MercurySolarStormClientState {
	private MercurySolarStormClientState() {}

	private static float intensity;
	private static boolean warning;
	private static float warningProgress;
	private static float visualStrength;

	public static void set(float intensity, boolean warning, float warningProgress, float visualStrength) {
		MercurySolarStormClientState.intensity = clamp01(intensity);
		MercurySolarStormClientState.warning = warning;
		MercurySolarStormClientState.warningProgress = clamp01(warningProgress);
		MercurySolarStormClientState.visualStrength = clamp01(visualStrength);
	}

	private static float clamp01(float v) {
		return Math.max(0f, Math.min(1f, v));
	}

	public static float getIntensity() {
		return intensity;
	}

	public static boolean isWarning() {
		return warning;
	}

	public static float getWarningProgress() {
		return warningProgress;
	}

	public static float getVisualStrength() {
		return visualStrength;
	}
}
