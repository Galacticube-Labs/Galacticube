package ru.galacticube.client.render.sky;

import java.util.List;

/**
 * Coloured-sky preset for the Proxima Centauri worlds: tinted sky box, red dwarf sun tint,
 * secondary stars (Alpha Centauri A/B) and flare reactivity.
 *
 * @param sky         base sky box colour (0..1)
 * @param flareSky    sky colour blended in at full flare strength
 * @param sun         sun disk tint (0..1)
 * @param extraStars  additional bright disks (Alpha Centauri A/B)
 * @param flareWorld  true when {@code ProximaFlareClientState} should tint this sky
 * @param starDim     star-field alpha multiplier (0..1)
 */
public record ProximaSkyStyle(float[] sky, float[] flareSky, float[] sun,
							  List<ExtraStar> extraStars, boolean flareWorld, float starDim) {

	/** A secondary star disk at a fixed azimuth offset / elevation (degrees). */
	public record ExtraStar(float azimuthDeg, float elevationDeg, float size, float r, float g, float b) {}

	/** Distant α Cen A/B from Proxima — well separated on the sphere (azimuth offsets from primary). */
	private static final List<ExtraStar> ALPHA_CEN = List.of(
			new ExtraStar(115f, 34f, 4.2f, 1.0f, 0.96f, 0.82f),   // Alpha Centauri A
			new ExtraStar(195f, 28f, 3.2f, 1.0f, 0.72f, 0.40f));  // Alpha Centauri B

	/** Proxima b: crimson sky, strong red sun, AC A/B high in the sky, flares tint the sky. */
	public static final ProximaSkyStyle B = new ProximaSkyStyle(
			new float[]{0.20f, 0.04f, 0.05f}, new float[]{1.0f, 0.45f, 0.18f},
			new float[]{1.0f, 0.22f, 0.12f}, ALPHA_CEN, true, 0.55f);

	/** Proxima d: furnace-orange sky, huge angry sun. */
	public static final ProximaSkyStyle D = new ProximaSkyStyle(
			new float[]{0.34f, 0.10f, 0.02f}, new float[]{1.0f, 0.62f, 0.20f},
			new float[]{1.0f, 0.30f, 0.10f}, ALPHA_CEN, true, 0.35f);

	/** Proxima c: near-black blue-violet sky, pinprick ember sun, AC stars bright. */
	public static final ProximaSkyStyle C = new ProximaSkyStyle(
			new float[]{0.01f, 0.015f, 0.04f}, new float[]{0.01f, 0.015f, 0.04f},
			new float[]{1.0f, 0.18f, 0.10f}, ALPHA_CEN, false, 1.0f);

	/**
	 * Binary companions: azimuth/elevation are offsets from the primary sun so they
	 * never stack on top of it (locked to the same day cycle).
	 */
	private static final List<ExtraStar> COMPANIONS_FROM_A = List.of(
			new ExtraStar(85f, 26f, 12.0f, 1.0f, 0.72f, 0.38f),   // α Cen B — clear of primary
			new ExtraStar(-130f, 20f, 2.4f, 1.0f, 0.32f, 0.18f)); // Proxima opposite arc

	private static final List<ExtraStar> COMPANIONS_FROM_B = List.of(
			new ExtraStar(85f, 26f, 13.5f, 1.0f, 0.96f, 0.85f),   // α Cen A
			new ExtraStar(-130f, 20f, 2.4f, 1.0f, 0.32f, 0.18f)); // Proxima

	/** α Cen A worlds: soft blue-white vacuum (habitable) — companions only, no black sky wash. */
	public static final ProximaSkyStyle ALPHA_CEN_A = new ProximaSkyStyle(
			new float[]{0.02f, 0.03f, 0.06f}, new float[]{0.02f, 0.03f, 0.06f},
			new float[]{1.0f, 0.98f, 0.88f}, COMPANIONS_FROM_A, false, 1.0f);

	/** Hotter α Cen A worlds (c): faint warm wash so the orange primary reads against the void. */
	public static final ProximaSkyStyle ALPHA_CEN_A_HOT = new ProximaSkyStyle(
			new float[]{0.06f, 0.03f, 0.01f}, new float[]{0.06f, 0.03f, 0.01f},
			new float[]{1.0f, 0.92f, 0.72f}, COMPANIONS_FROM_A, false, 0.95f);

	/** Cold α Cen A d: deep blue-grey void. */
	public static final ProximaSkyStyle ALPHA_CEN_A_COLD = new ProximaSkyStyle(
			new float[]{0.015f, 0.02f, 0.04f}, new float[]{0.015f, 0.02f, 0.04f},
			new float[]{0.92f, 0.94f, 1.0f}, COMPANIONS_FROM_A, false, 1.0f);

	public static final ProximaSkyStyle ALPHA_CEN_B = new ProximaSkyStyle(
			new float[]{0.04f, 0.02f, 0.01f}, new float[]{0.04f, 0.02f, 0.01f},
			new float[]{1.0f, 0.72f, 0.40f}, COMPANIONS_FROM_B, false, 1.0f);

	public static final ProximaSkyStyle ALPHA_CEN_B_HOT = new ProximaSkyStyle(
			new float[]{0.07f, 0.025f, 0.01f}, new float[]{0.07f, 0.025f, 0.01f},
			new float[]{1.0f, 0.62f, 0.32f}, COMPANIONS_FROM_B, false, 0.9f);

	/** Barnard's Star (quiet M4V): deep red-black sky, ember sun — no companions. */
	public static final ProximaSkyStyle BARNARD = new ProximaSkyStyle(
			new float[]{0.04f, 0.01f, 0.01f}, new float[]{0.04f, 0.01f, 0.01f},
			new float[]{1.0f, 0.22f, 0.08f}, List.of(), false, 1.0f);
}
