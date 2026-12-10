package ru.galacticube.content;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import ru.galacticube.GalacticubeMod;

public final class GCDimensions {
	private GCDimensions() {}

	public static final RegistryKey<World> MOON_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("moon"));
	public static final RegistryKey<World> MARS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("mars"));
	public static final RegistryKey<World> PHOBOS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("phobos"));
	public static final RegistryKey<World> DEIMOS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("deimos"));
	public static final RegistryKey<World> VENUS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("venus"));
	public static final RegistryKey<World> MERCURY_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("mercury"));
	// Jupiter moons
	public static final RegistryKey<World> IO_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("io"));
	public static final RegistryKey<World> EUROPA_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("europa"));
	// Saturn moons
	public static final RegistryKey<World> TITAN_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("titan"));
	public static final RegistryKey<World> ENCELADUS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("enceladus"));
	// Uranus moons
	public static final RegistryKey<World> MIRANDA_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("miranda"));
	public static final RegistryKey<World> ARIEL_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("ariel"));
	public static final RegistryKey<World> UMBRIEL_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("umbriel"));
	// Neptune moons
	public static final RegistryKey<World> TRITON_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("triton"));
	public static final RegistryKey<World> NEREID_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("nereid"));
	// Dwarf planets
	public static final RegistryKey<World> PLUTO_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("pluto"));
	public static final RegistryKey<World> CERES_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("ceres"));
	// Additional Jupiter moons
	public static final RegistryKey<World> GANYMEDE_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("ganymede"));
	public static final RegistryKey<World> CALLISTO_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("callisto"));
	// Additional Saturn moons
	public static final RegistryKey<World> RHEA_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("rhea"));
	public static final RegistryKey<World> IAPETUS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("iapetus"));
	// Additional Uranus moons
	public static final RegistryKey<World> OBERON_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("oberon"));
	public static final RegistryKey<World> TITANIA_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("titania"));
	// Kuiper Belt
	public static final RegistryKey<World> DEEDEE_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("deedee"));
	// Asteroid belt
	public static final RegistryKey<World> ASTEROID_BELT_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("asteroid_belt"));
	/** Player-buildable Earth orbit void (stations). */
	public static final RegistryKey<World> EARTH_ORBIT_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("earth_orbit"));
	// Saturn rings
	public static final RegistryKey<World> SATURN_RINGS_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("saturn_rings"));
	// Alpha Centauri A planets
	public static final RegistryKey<World> ALPHA_CENTAURI_A_B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("alpha_centauri_a_b"));
	public static final RegistryKey<World> ALPHA_CENTAURI_A_C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("alpha_centauri_a_c"));
	public static final RegistryKey<World> ALPHA_CENTAURI_A_D_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("alpha_centauri_a_d"));
	// Alpha Centauri B planets
	public static final RegistryKey<World> ALPHA_CENTAURI_B_B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("alpha_centauri_b_b"));
	public static final RegistryKey<World> ALPHA_CENTAURI_B_C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("alpha_centauri_b_c"));
	// Proxima Centauri (2.1)
	public static final RegistryKey<World> PROXIMA_B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("proxima_b"));
	public static final RegistryKey<World> PROXIMA_D_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("proxima_d"));
	public static final RegistryKey<World> PROXIMA_C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("proxima_c"));
	// Real exoplanets
	public static final RegistryKey<World> KEPLER_22B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("kepler_22b"));
	public static final RegistryKey<World> KEPLER_138B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("kepler_138b"));
	public static final RegistryKey<World> KEPLER_138C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("kepler_138c"));
	public static final RegistryKey<World> KEPLER_138D_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("kepler_138d"));
	public static final RegistryKey<World> K2_18B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("k2_18b"));
	public static final RegistryKey<World> K2_18C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("k2_18c"));
	public static final RegistryKey<World> GJ_1214B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("gj_1214b"));
	public static final RegistryKey<World> TOI_1452B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("toi_1452b"));
	// Barnard's Star
	public static final RegistryKey<World> BARNARD_B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("barnard_b"));
	public static final RegistryKey<World> BARNARD_C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("barnard_c"));
	public static final RegistryKey<World> BARNARD_D_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("barnard_d"));
	// K2V system planets
	public static final RegistryKey<World> K2V_B_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("k2v_b"));
	public static final RegistryKey<World> K2V_C_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("k2v_c"));
	public static final RegistryKey<World> K2V_D_E_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticubeMod.id("k2v_d_e"));

	public static void register() {
		// Dimensions are defined via data pack JSON (data/galacticube/dimension/*)
	}
}
