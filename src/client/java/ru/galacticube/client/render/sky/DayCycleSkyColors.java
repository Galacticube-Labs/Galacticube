package ru.galacticube.client.render.sky;

import net.minecraft.util.math.MathHelper;

/**
 * Samples atmospheric sky RGB across a full day cycle from {@code skyAngle}
 * (0 ≈ noon, 0.25 sunset, 0.5 midnight, 0.75 sunrise).
 */
public final class DayCycleSkyColors {
	private DayCycleSkyColors() {}

	public record Rgb(float r, float g, float b) {
		public float[] asArray() {
			return new float[]{r, g, b};
		}
	}

	/**
	 * Mars: butterscotch day, pink-dust dawn/dusk, dark red night.
	 * Real Mars “blue sunset” is only near the disc — drawn as the sun aureole
	 * in {@code MarsVacuumSkyRenderer}, not as a whole-sky wash (that looked Earth-blue).
	 */
	public static final Palette MARS = new Palette(
			new Rgb(0.04f, 0.02f, 0.03f),   // night
			new Rgb(0.55f, 0.28f, 0.35f),   // dawn (pink-dust)
			new Rgb(0.62f, 0.40f, 0.20f),   // day butterscotch
			new Rgb(0.72f, 0.36f, 0.20f)    // dusk warm dust (not sky-blue)
	);

	/** Venus: always hazy yellow, cooler/dimmer at night, hotter orange at dusk. */
	public static final Palette VENUS = new Palette(
			new Rgb(0.22f, 0.16f, 0.06f),
			new Rgb(0.75f, 0.55f, 0.22f),
			new Rgb(0.90f, 0.74f, 0.30f),
			new Rgb(0.95f, 0.48f, 0.16f)
	);

	/** Titan: orange haze — deep brown night, bright apricot day, red dusk. */
	public static final Palette TITAN = new Palette(
			new Rgb(0.12f, 0.05f, 0.03f),
			new Rgb(0.70f, 0.35f, 0.18f),
			new Rgb(0.90f, 0.55f, 0.22f),
			new Rgb(0.78f, 0.28f, 0.12f)
	);

	/** Pluto: very thin N₂ haze — near-black night, pale blue-grey day band, amber-grey dusk. */
	public static final Palette PLUTO = new Palette(
			new Rgb(0.02f, 0.02f, 0.04f),
			new Rgb(0.30f, 0.26f, 0.34f),
			new Rgb(0.40f, 0.44f, 0.56f),
			new Rgb(0.42f, 0.30f, 0.30f)
	);

	/** Triton: thin nitrogen sky — black night, cold cyan day, pinkish dusk. */
	public static final Palette TRITON = new Palette(
			new Rgb(0.02f, 0.03f, 0.05f),
			new Rgb(0.28f, 0.34f, 0.42f),
			new Rgb(0.34f, 0.52f, 0.62f),
			new Rgb(0.44f, 0.34f, 0.44f)
	);

	/** Habitable / ocean exoplanet (G-star): Earth-like blue day, warm dawn/dusk, dark night. */
	public static final Palette OCEAN_EXO = new Palette(
			new Rgb(0.02f, 0.03f, 0.06f),
			new Rgb(0.55f, 0.42f, 0.42f),
			new Rgb(0.26f, 0.48f, 0.78f),
			new Rgb(0.68f, 0.40f, 0.30f)
	);

	/** Red-dwarf (M-star) habitable world: dim rust-red day, deep maroon night, ember dusk. */
	public static final Palette RED_DWARF_EXO = new Palette(
			new Rgb(0.05f, 0.02f, 0.02f),
			new Rgb(0.42f, 0.22f, 0.20f),
			new Rgb(0.52f, 0.30f, 0.24f),
			new Rgb(0.46f, 0.18f, 0.12f)
	);

	/**
	 * Atmosphere palette for a Galacticube dimension by its path (e.g. {@code "pluto"}),
	 * or {@code null} for airless worlds that must keep a black vacuum sky.
	 */
	public static Palette atmosphereFor(String dimensionPath) {
		return switch (dimensionPath) {
			case "pluto" -> PLUTO;
			case "triton" -> TRITON;
			// Ocean / habitable exoplanets around sun-like stars
			case "kepler_22b", "toi_1452b", "k2_18b" -> OCEAN_EXO;
			// Water / terrestrial worlds around red dwarfs
			case "kepler_138b", "kepler_138c", "kepler_138d", "k2_18c", "gj_1214b" -> RED_DWARF_EXO;
			default -> null; // airless → black vacuum
		};
	}

	public record Palette(Rgb night, Rgb dawn, Rgb day, Rgb dusk) {
		public Rgb sample(float skyAngle) {
			float t = skyAngle - MathHelper.floor(skyAngle);
			// Keyframes along the day (skyAngle):
			// 0.00 day → 0.18 hold day → 0.25 dusk peak → 0.35 night → 0.50 night
			// → 0.65 night → 0.75 dawn peak → 0.85 day → 1.00 day
			if (t < 0.18f) {
				return day;
			}
			if (t < 0.25f) {
				return lerp(day, dusk, (t - 0.18f) / 0.07f);
			}
			if (t < 0.35f) {
				return lerp(dusk, night, (t - 0.25f) / 0.10f);
			}
			if (t < 0.65f) {
				return night;
			}
			if (t < 0.75f) {
				return lerp(night, dawn, (t - 0.65f) / 0.10f);
			}
			if (t < 0.85f) {
				return lerp(dawn, day, (t - 0.75f) / 0.10f);
			}
			return day;
		}
	}

	/** Generic flare/atmosphere worlds: tint base day color through dawn/dusk/night. */
	public static Rgb sampleTinted(float skyAngle, float dayR, float dayG, float dayB) {
		Rgb day = new Rgb(dayR, dayG, dayB);
		Rgb night = new Rgb(dayR * 0.12f, dayG * 0.10f, dayB * 0.14f);
		Rgb dawn = new Rgb(
				MathHelper.clamp(dayR * 0.85f + 0.15f, 0f, 1f),
				MathHelper.clamp(dayG * 0.55f + 0.08f, 0f, 1f),
				MathHelper.clamp(dayB * 0.45f + 0.18f, 0f, 1f));
		Rgb dusk = new Rgb(
				MathHelper.clamp(dayR * 0.95f + 0.05f, 0f, 1f),
				MathHelper.clamp(dayG * 0.45f, 0f, 1f),
				MathHelper.clamp(dayB * 0.25f + 0.05f, 0f, 1f));
		return new Palette(night, dawn, day, dusk).sample(skyAngle);
	}

	private static Rgb lerp(Rgb a, Rgb b, float t) {
		t = MathHelper.clamp(t, 0f, 1f);
		return new Rgb(
				MathHelper.lerp(t, a.r, b.r),
				MathHelper.lerp(t, a.g, b.g),
				MathHelper.lerp(t, a.b, b.b));
	}
}
