package ru.galacticube.client.render.sky;

import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

import java.util.Optional;

/**
 * Vacuum sky presets for {@link GalacticSkyRenderer} (same as Moon: black + sun + vanilla stars).
 * <p>
 * Sol-system sun disks: white PNG on airless bodies; Venus yellow-orange through haze;
 * Mars white-yellow (blue sunset aureole is drawn in {@link MarsVacuumSkyRenderer}).
 */
public final class PlanetSkyConfigs {
	private PlanetSkyConfigs() {}

	private static final Identifier TEX_EARTH = GalacticubeMod.id("textures/gui/planet_earth.png");
	private static final Identifier TEX_MARS = GalacticubeMod.id("textures/gui/planet_mars.png");
	private static final Identifier TEX_JUPITER = GalacticubeMod.id("textures/gui/planet_jupiter.png");
	private static final Identifier TEX_SATURN = GalacticubeMod.id("textures/gui/planet_saturn.png");
	private static final Identifier TEX_URANUS = GalacticubeMod.id("textures/gui/planet_uranus.png");
	private static final Identifier TEX_NEPTUNE = GalacticubeMod.id("textures/gui/planet_neptune.png");

	/** Recolored vanilla sun.png — true white core (no yellow cast). */
	public static final Identifier TEX_SUN_WHITE = PlanetSkyConfig.WHITE_SUN;
	public static final Identifier TEX_SUN_VANILLA = PlanetSkyConfig.VANILLA_SUN;
	public static final Identifier TEX_SUN_RED = PlanetSkyConfig.RED_DWARF_SUN;

	/** Neutral tint when using {@link #TEX_SUN_WHITE}. */
	public static final float[] SOL_WHITE = {1.0f, 1.0f, 1.0f};
	/** Venus: yellow-orange through sulfuric clouds (vanilla sun.png). */
	public static final float[] SOL_VENUS = {1.0f, 0.72f, 0.28f};
	/** Mars daytime disk: white-yellow on vanilla sun.png. */
	public static final float[] SOL_MARS = {1.0f, 0.98f, 0.88f};

	/** Black void, white Sol, stars — no parent body. */
	public static PlanetSkyConfig vacuum(float sunSizeFactor) {
		return vacuum(sunSizeFactor, 1.0f, SOL_WHITE, TEX_SUN_WHITE);
	}

	/** Vacuum sky with explicit sun brightness (distant worlds). */
	public static PlanetSkyConfig vacuum(float sunSizeFactor, float sunBrightness) {
		return vacuum(sunSizeFactor, sunBrightness, SOL_WHITE, TEX_SUN_WHITE);
	}

	public static PlanetSkyConfig vacuum(float sunSizeFactor, float sunBrightness, float[] rgb) {
		Identifier tex = (rgb == SOL_WHITE) ? TEX_SUN_WHITE : TEX_SUN_VANILLA;
		return vacuum(sunSizeFactor, sunBrightness, rgb, tex);
	}

	public static PlanetSkyConfig vacuum(float sunSizeFactor, float sunBrightness, float[] rgb, Identifier sunTex) {
		return new PlanetSkyConfig(10842L, 1500, 0.0f, false, sunSizeFactor, Optional.empty(), 0.0f, 0,
				sunBrightness, rgb[0], rgb[1], rgb[2], sunTex);
	}

	/** Same as vacuum, plus a parent planet/moon billboard high in the sky. White Sol. */
	public static PlanetSkyConfig vacuumWithParent(float sunSizeFactor, Identifier parentTex, float parentRadius) {
		return new PlanetSkyConfig(10842L, 1500, 0.0f, false, sunSizeFactor, Optional.of(parentTex), parentRadius, 0,
				1.0f, SOL_WHITE[0], SOL_WHITE[1], SOL_WHITE[2], TEX_SUN_WHITE);
	}

	public static final PlanetSkyConfig MOON = vacuumWithParent(1.0f, TEX_EARTH, 0.125f);

	public static final PlanetSkyConfig MERCURY = vacuum(2.8f);
	public static final PlanetSkyConfig VENUS = vacuum(1.25f, 1.0f, SOL_VENUS, TEX_SUN_VANILLA);
	public static final PlanetSkyConfig MARS = vacuum(0.85f, 1.0f, SOL_MARS, TEX_SUN_VANILLA);
	/** Phobos sees a large Mars; Deimos farther / smaller. */
	public static final PlanetSkyConfig PHOBOS = vacuumWithParent(0.85f, TEX_MARS, 0.16f);
	public static final PlanetSkyConfig DEIMOS = vacuumWithParent(0.85f, TEX_MARS, 0.09f);
	public static final PlanetSkyConfig PLUTO = vacuum(0.22f);
	/**
	 * DeeDee at ~92 AU: angular size scales ≈1/AU vs Earth (factor 1/92).
	 * Brightness eased (not full 1/d²) so the speck stays readable as a cold distant sun.
	 */
	public static final PlanetSkyConfig DEEDEE = vacuum(1.0f / 92.0f, 0.55f, new float[]{0.95f, 0.96f, 1.0f}, TEX_SUN_WHITE);
	public static final PlanetSkyConfig CERES = vacuum(0.65f);
	public static final PlanetSkyConfig ASTEROID_BELT = vacuum(0.65f);

	public static final PlanetSkyConfig IO = vacuumWithParent(0.55f, TEX_JUPITER, 0.12f);
	public static final PlanetSkyConfig EUROPA = vacuumWithParent(0.55f, TEX_JUPITER, 0.10f);
	public static final PlanetSkyConfig GANYMEDE = vacuumWithParent(0.55f, TEX_JUPITER, 0.08f);
	public static final PlanetSkyConfig CALLISTO = vacuumWithParent(0.55f, TEX_JUPITER, 0.06f);

	/** Close to Saturn — giant parent disk. */
	public static final PlanetSkyConfig SATURN_RINGS = vacuumWithParent(0.45f, TEX_SATURN, 0.22f);
	public static final PlanetSkyConfig TITAN = vacuumWithParent(0.45f, TEX_SATURN, 0.06f);
	public static final PlanetSkyConfig ENCELADUS = vacuumWithParent(0.45f, TEX_SATURN, 0.11f);
	public static final PlanetSkyConfig RHEA = vacuumWithParent(0.45f, TEX_SATURN, 0.08f);
	public static final PlanetSkyConfig IAPETUS = vacuumWithParent(0.45f, TEX_SATURN, 0.05f);

	public static final PlanetSkyConfig MIRANDA = vacuumWithParent(0.32f, TEX_URANUS, 0.10f);
	public static final PlanetSkyConfig ARIEL = vacuumWithParent(0.32f, TEX_URANUS, 0.08f);
	public static final PlanetSkyConfig UMBRIEL = vacuumWithParent(0.32f, TEX_URANUS, 0.085f);
	public static final PlanetSkyConfig TITANIA = vacuumWithParent(0.32f, TEX_URANUS, 0.07f);
	public static final PlanetSkyConfig OBERON = vacuumWithParent(0.32f, TEX_URANUS, 0.06f);

	public static final PlanetSkyConfig TRITON = vacuumWithParent(0.28f, TEX_NEPTUNE, 0.09f);
	public static final PlanetSkyConfig NEREID = vacuumWithParent(0.28f, TEX_NEPTUNE, 0.05f);

	/** Shared fallback; prefer per-planet α Cen configs below. */
	public static final PlanetSkyConfig ALPHA_CEN = vacuum(1.05f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	public static final PlanetSkyConfig ALPHA_CEN_A_B = vacuum(1.12f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	public static final PlanetSkyConfig ALPHA_CEN_A_C = vacuum(1.28f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	public static final PlanetSkyConfig ALPHA_CEN_A_D = vacuum(0.88f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	public static final PlanetSkyConfig ALPHA_CEN_B_B = vacuum(0.95f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	public static final PlanetSkyConfig ALPHA_CEN_B_C = vacuum(1.18f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	/** Generic M-dwarf exoplanet — reddish disk (not Sol yellow). */
	public static final float[] M_DWARF = {1.0f, 0.32f, 0.14f};
	/** Proxima Centauri worlds: red dwarf disk sizes (b habitable zone, d scorched, c far). */
	public static final PlanetSkyConfig PROXIMA_B = vacuum(1.6f, 1.0f, M_DWARF, TEX_SUN_RED);
	public static final PlanetSkyConfig PROXIMA_D = vacuum(3.2f, 1.0f, M_DWARF, TEX_SUN_RED);
	public static final PlanetSkyConfig PROXIMA_C = vacuum(0.3f, 0.7f, M_DWARF, TEX_SUN_RED);
	public static final PlanetSkyConfig EXO_G = vacuum(1.0f, 1.0f, SOL_WHITE, TEX_SUN_VANILLA);
	/** Baked red disc — Iris often ignores setShaderColor tint on white/vanilla sun. */
	public static final PlanetSkyConfig EXO_M = vacuum(0.52f, 1.0f, M_DWARF, TEX_SUN_RED);
	/** Barnard's Star M4V — quiet red dwarf, slightly larger on close-in b. */
	public static final PlanetSkyConfig BARNARD_B = vacuum(0.85f, 1.0f, M_DWARF, TEX_SUN_RED);
	public static final PlanetSkyConfig BARNARD_C = vacuum(0.55f, 0.95f, M_DWARF, TEX_SUN_RED);
	public static final PlanetSkyConfig BARNARD_D = vacuum(0.35f, 0.75f, M_DWARF, TEX_SUN_RED);
}
