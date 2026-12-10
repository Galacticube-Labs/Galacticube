package ru.galacticube.client.render.sky;

import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

import java.util.Optional;

/**
 * Declarative parameters for {@link GalacticSkyRenderer} (shared across dimensions).
 * <p>
 * Keeps tuning values out of rendering code so other worlds can reuse the same renderer
 * with different presets (Mars, Europa, exoplanets, …).
 */
public record PlanetSkyConfig(
		/** PRNG seed for reproducible star positions. */
		long starSeed,
		/** Number of star quads; 3500–5500 is a good balance for 1.20.1 laptops. */
		int starCount,
		/**
		 * Multiplier for Milky Way / dust band vertex colors (0 = off).
		 * Keep low: base sky must stay ink-black; dust is additive “film”.
		 */
		float milkyWayIntensity,
		/** If true, draws a soft zodiacal cone and a few airglow patches (very subtle on the Moon). */
		boolean zodiacalLight,
		/** Angular diameter factor for the solar disk (1.0 ≈ Earth distance). */
		float sunSizeFactor,
		/**
		 * Optional large textured billboard (e.g. Earth as seen from the Moon).
		 * Empty = skip this pass entirely.
		 */
		Optional<Identifier> earthBillboardTexture,
		/** Disk radius as a fraction of {@link GcSkyMath#SKY_RADIUS} when the billboard is present. */
		float earthBillboardRadius,
		/** Optional faint purple/blue nebula wisps (count 0–6). */
		int nebulaWispCount,
		/**
		 * Multiplier for sun texture RGB/alpha (1 = normal). Distant worlds use &lt; 1 so the
		 * tiny disk still reads as a cold, far star without blooming like a local sun.
		 */
		float sunBrightness,
		/** Host-star disk tint (0..1). Multiplied with {@link #sunTexture()}. */
		float sunR,
		float sunG,
		float sunB,
		/**
		 * Sun disk texture. White Sol worlds use {@code galacticube:…/sun_white.png};
		 * tinted stars keep vanilla {@code textures/environment/sun.png}.
		 */
		Identifier sunTexture
) {
	public static final Identifier VANILLA_SUN = new Identifier("textures/environment/sun.png");
	public static final Identifier WHITE_SUN = GalacticubeMod.id("textures/environment/sun_white.png");
	/** Same 8×8 square as {@link #WHITE_SUN}, baked crimson — Iris ignores setShaderColor. */
	public static final Identifier RED_DWARF_SUN = GalacticubeMod.id("textures/environment/sun_red_dwarf.png");

	/** Backward-compatible: full brightness, white disk texture. */
	public PlanetSkyConfig(
			long starSeed,
			int starCount,
			float milkyWayIntensity,
			boolean zodiacalLight,
			float sunSizeFactor,
			Optional<Identifier> earthBillboardTexture,
			float earthBillboardRadius,
			int nebulaWispCount
	) {
		this(starSeed, starCount, milkyWayIntensity, zodiacalLight, sunSizeFactor,
				earthBillboardTexture, earthBillboardRadius, nebulaWispCount,
				1.0f, 1.0f, 1.0f, 1.0f, WHITE_SUN);
	}

	/** Backward-compatible: white disk with custom brightness. */
	public PlanetSkyConfig(
			long starSeed,
			int starCount,
			float milkyWayIntensity,
			boolean zodiacalLight,
			float sunSizeFactor,
			Optional<Identifier> earthBillboardTexture,
			float earthBillboardRadius,
			int nebulaWispCount,
			float sunBrightness
	) {
		this(starSeed, starCount, milkyWayIntensity, zodiacalLight, sunSizeFactor,
				earthBillboardTexture, earthBillboardRadius, nebulaWispCount,
				sunBrightness, 1.0f, 1.0f, 1.0f, WHITE_SUN);
	}
}
