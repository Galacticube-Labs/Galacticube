package ru.galacticube.client.render.weather;

/** Client mirror of the Proxima flare state (synced by ProximaFlareManager). */
public final class ProximaFlareClientState {
	private ProximaFlareClientState() {}

	private static float intensity;
	private static boolean warning;
	private static float warningProgress;
	private static float visualStrength;

	public static void set(float intensity, boolean warning, float warningProgress, float visualStrength) {
		ProximaFlareClientState.intensity = clamp01(intensity);
		ProximaFlareClientState.warning = warning;
		ProximaFlareClientState.warningProgress = clamp01(warningProgress);
		ProximaFlareClientState.visualStrength = clamp01(visualStrength);
	}

	public static void reset() {
		set(0f, false, 0f, 0f);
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
