package ru.galacticube.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.worldgen.feature.MoonCrackFeature;
import ru.galacticube.worldgen.feature.MoonCraterFeature;
import ru.galacticube.worldgen.feature.MoonRuinFeature;
import ru.galacticube.worldgen.feature.MoonPlateauFeature;
import ru.galacticube.worldgen.feature.MoonSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.MarsSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.VenusSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.VenusCalderaFeature;
import ru.galacticube.worldgen.feature.VenusRidgeFeature;
import ru.galacticube.worldgen.feature.MercurySurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.MercuryCraterFeature;
import ru.galacticube.worldgen.feature.IoSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.IoVolcanicReliefFeature;
import ru.galacticube.worldgen.feature.EuropaSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.EuropaDoubleRidgeFeature;
import ru.galacticube.worldgen.feature.TitanSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.EnceladusSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.EnceladusCryovolcanoFeature;
import ru.galacticube.worldgen.feature.EnceladusIceCrystalClusterFeature;
import ru.galacticube.worldgen.feature.IapetusSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.IapetusRidgeFeature;
import ru.galacticube.worldgen.feature.PhobosSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.PhobosCraterFeature;
import ru.galacticube.worldgen.feature.PhobosStickneyFeature;
import ru.galacticube.worldgen.feature.DeimosSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.DeimosCraterFeature;
import ru.galacticube.worldgen.feature.MirandaSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.ArielSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.UmbrielSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.TritonSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.TritonGeyserFeature;
import ru.galacticube.worldgen.feature.NereidSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.PlutoSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.CeresSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.GanymedeSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.GanymedeReliefFeature;
import ru.galacticube.worldgen.feature.CallistoSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.CallistoReliefFeature;
import ru.galacticube.worldgen.feature.RheaSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.OberonSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.TitaniaSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.DeedeeSurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.AsteroidFieldFeature;
import ru.galacticube.worldgen.feature.CaveOilFeature;
import ru.galacticube.worldgen.feature.SurfaceOilSeepFeature;
import ru.galacticube.worldgen.feature.SaturnRingsFieldFeature;

public final class GCWorldgen {
	private GCWorldgen() {}

	public static final RegistryKey<Biome> MOON_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("moon"));
	public static final RegistryKey<Biome> MARS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("mars"));
	/** Rare polar ice-spikes pockets on Mars (vanilla ice_spike / ice_patch features). */
	public static final RegistryKey<Biome> MARS_ICE_SPIKES_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("mars_ice_spikes"));
	public static final RegistryKey<Biome> VENUS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("venus"));
	public static final RegistryKey<Biome> MERCURY_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("mercury"));
	// Jupiter Moons
	public static final RegistryKey<Biome> IO_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("io"));
	public static final RegistryKey<Biome> EUROPA_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("europa"));
	// Saturn Moons
	public static final RegistryKey<Biome> TITAN_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("titan"));
	public static final RegistryKey<Biome> ENCELADUS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("enceladus"));
	// Uranus Moons
	public static final RegistryKey<Biome> MIRANDA_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("miranda"));
	public static final RegistryKey<Biome> ARIEL_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("ariel"));
	public static final RegistryKey<Biome> UMBRIEL_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("umbriel"));
	// Neptune Moons
	public static final RegistryKey<Biome> TRITON_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("triton"));
	public static final RegistryKey<Biome> NEREID_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("nereid"));
	// Dwarf Planets
	public static final RegistryKey<Biome> PLUTO_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("pluto"));
	public static final RegistryKey<Biome> CERES_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("ceres"));
	// Additional Jupiter Moons
	public static final RegistryKey<Biome> GANYMEDE_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("ganymede"));
	public static final RegistryKey<Biome> CALLISTO_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("callisto"));
	// Additional Saturn Moons
	public static final RegistryKey<Biome> RHEA_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("rhea"));
	public static final RegistryKey<Biome> IAPETUS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("iapetus"));
	// Mars moons
	public static final RegistryKey<Biome> PHOBOS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("phobos"));
	public static final RegistryKey<Biome> DEIMOS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("deimos"));
	// Additional Uranus Moons
	public static final RegistryKey<Biome> OBERON_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("oberon"));
	public static final RegistryKey<Biome> TITANIA_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("titania"));
	public static final RegistryKey<Biome> DEEDEE_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("deedee"));
	// Asteroid Belt
	public static final RegistryKey<Biome> ASTEROID_BELT_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("asteroid_belt"));
	public static final RegistryKey<Biome> SATURN_RINGS_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("saturn_rings"));
	// Alpha Centauri A
	public static final RegistryKey<Biome> ALPHA_CENTAURI_A_B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("alpha_centauri_a_b"));
	public static final RegistryKey<Biome> ALPHA_CENTAURI_A_C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("alpha_centauri_a_c"));
	public static final RegistryKey<Biome> ALPHA_CENTAURI_A_D_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("alpha_centauri_a_d"));
	// Alpha Centauri B
	public static final RegistryKey<Biome> ALPHA_CENTAURI_B_B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("alpha_centauri_b_b"));
	public static final RegistryKey<Biome> ALPHA_CENTAURI_B_C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("alpha_centauri_b_c"));
	// Proxima Centauri (2.1)
	public static final RegistryKey<Biome> PROXIMA_B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("proxima_b"));
	public static final RegistryKey<Biome> PROXIMA_D_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("proxima_d"));
	public static final RegistryKey<Biome> PROXIMA_C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("proxima_c"));

	// Real exoplanets (water worlds / hycean / mini-neptune)
	public static final RegistryKey<Biome> KEPLER_22B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("kepler_22b"));
	public static final RegistryKey<Biome> KEPLER_138B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("kepler_138b"));
	public static final RegistryKey<Biome> KEPLER_138C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("kepler_138c"));
	public static final RegistryKey<Biome> KEPLER_138D_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("kepler_138d"));
	public static final RegistryKey<Biome> K2_18B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("k2_18b"));
	public static final RegistryKey<Biome> K2_18C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("k2_18c"));
	public static final RegistryKey<Biome> GJ_1214B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("gj_1214b"));
	public static final RegistryKey<Biome> TOI_1452B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("toi_1452b"));
	// Barnard's Star
	public static final RegistryKey<Biome> BARNARD_B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("barnard_b"));
	public static final RegistryKey<Biome> BARNARD_C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("barnard_c"));
	public static final RegistryKey<Biome> BARNARD_D_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("barnard_d"));

	// Fictional system K2V
	public static final RegistryKey<Biome> K2V_B_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("k2v_b"));
	public static final RegistryKey<Biome> K2V_C_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("k2v_c"));
	public static final RegistryKey<Biome> K2V_D_E_BIOME = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("k2v_d_e"));

	public static final RegistryKey<PlacedFeature> MOON_CRATERS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("moon_craters"));
	public static final RegistryKey<PlacedFeature> MOON_PLATEAUS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("moon_plateaus"));
	public static final RegistryKey<PlacedFeature> MOON_CRACKS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("moon_cracks"));
	public static final RegistryKey<PlacedFeature> MOON_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("moon_surface"));
	public static final RegistryKey<PlacedFeature> LUNAR_IRON_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("lunar_iron_ore"));
	public static final RegistryKey<PlacedFeature> CAVE_OIL = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("cave_oil"));
	public static final RegistryKey<PlacedFeature> SURFACE_OIL_SEEP = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("surface_oil_seep"));
	public static final RegistryKey<PlacedFeature> MARS_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("mars_surface"));
	public static final RegistryKey<PlacedFeature> MARS_IRON_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("mars_iron_ore"));
	// Global ores (on all planets/moons)
	public static final RegistryKey<PlacedFeature> TITANIUM_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("titanium_ore"));
	public static final RegistryKey<PlacedFeature> NICKEL_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("nickel_ore"));
	public static final RegistryKey<PlacedFeature> URANIUM_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("uranium_ore"));
	public static final RegistryKey<PlacedFeature> PLANET_IRON_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("planet_iron_ore"));
	public static final RegistryKey<PlacedFeature> PLANET_NICKEL_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("planet_nickel_ore"));
	public static final RegistryKey<PlacedFeature> PLANET_TITANIUM_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("planet_titanium_ore"));
	public static final RegistryKey<PlacedFeature> PLANET_URANIUM_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("planet_uranium_ore"));
	public static final RegistryKey<PlacedFeature> VENUS_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("venus_surface"));
	public static final RegistryKey<PlacedFeature> VENUS_CALDERAS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("venus_calderas"));
	public static final RegistryKey<PlacedFeature> VENUS_RIDGES = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("venus_ridges"));
	public static final RegistryKey<PlacedFeature> MERCURY_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("mercury_surface"));
	public static final RegistryKey<PlacedFeature> MERCURY_CRATERS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("mercury_craters"));
	public static final RegistryKey<PlacedFeature> TURQUOISE_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("turquoise_ore"));
	public static final RegistryKey<PlacedFeature> SOLAR_CRYSTAL_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("solar_crystal_ore"));
	// Jupiter Moons
	public static final RegistryKey<PlacedFeature> IO_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("io_surface"));
	public static final RegistryKey<PlacedFeature> IO_VOLCANIC_RELIEF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("io_volcanic_relief"));
	public static final RegistryKey<PlacedFeature> EUROPA_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("europa_surface"));
	public static final RegistryKey<PlacedFeature> EUROPA_DOUBLE_RIDGES = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("europa_double_ridges"));
	// Saturn Moons
	public static final RegistryKey<PlacedFeature> TITAN_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("titan_surface"));
	public static final RegistryKey<PlacedFeature> ENCELADUS_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("enceladus_surface"));
	public static final RegistryKey<PlacedFeature> ENCELADUS_CRYOVOLCANO = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("enceladus_cryovolcano"));
	public static final RegistryKey<PlacedFeature> ENCELADUS_ICE_CRYSTAL_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("enceladus_ice_crystal_ore"));
	public static final RegistryKey<PlacedFeature> ENCELADUS_ICE_CRYSTAL_CLUSTER = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("enceladus_ice_crystal_cluster"));
	public static final RegistryKey<PlacedFeature> IAPETUS_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("iapetus_surface"));
	public static final RegistryKey<PlacedFeature> IAPETUS_RIDGE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("iapetus_ridge"));
	public static final RegistryKey<PlacedFeature> PHOBOS_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("phobos_surface"));
	public static final RegistryKey<PlacedFeature> PHOBOS_CRATERS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("phobos_craters"));
	public static final RegistryKey<PlacedFeature> PHOBOS_STICKNEY = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("phobos_stickney"));
	public static final RegistryKey<PlacedFeature> DEIMOS_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("deimos_surface"));
	public static final RegistryKey<PlacedFeature> DEIMOS_CRATERS = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("deimos_craters"));
	// Uranus Moons
	public static final RegistryKey<PlacedFeature> MIRANDA_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("miranda_surface"));
	public static final RegistryKey<PlacedFeature> ARIEL_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("ariel_surface"));
	public static final RegistryKey<PlacedFeature> UMBRIEL_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("umbriel_surface"));
	// Neptune Moons
	public static final RegistryKey<PlacedFeature> TRITON_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("triton_surface"));
	public static final RegistryKey<PlacedFeature> TRITON_GEYSER = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("triton_geyser"));
	public static final RegistryKey<PlacedFeature> NEREID_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("nereid_surface"));
	// Dwarf Planets
	public static final RegistryKey<PlacedFeature> PLUTO_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("pluto_surface"));
	public static final RegistryKey<PlacedFeature> CERES_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("ceres_surface"));
	public static final RegistryKey<PlacedFeature> CERES_SALT_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("ceres_salt_ore"));
	// Additional Jupiter Moons
	public static final RegistryKey<PlacedFeature> GANYMEDE_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("ganymede_surface"));
	public static final RegistryKey<PlacedFeature> GANYMEDE_RELIEF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("ganymede_relief"));
	public static final RegistryKey<PlacedFeature> CALLISTO_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("callisto_surface"));
	public static final RegistryKey<PlacedFeature> CALLISTO_RELIEF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("callisto_relief"));
	// Additional Saturn Moons
	public static final RegistryKey<PlacedFeature> RHEA_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("rhea_surface"));
	// Additional Uranus Moons
	public static final RegistryKey<PlacedFeature> OBERON_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("oberon_surface"));
	public static final RegistryKey<PlacedFeature> TITANIA_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("titania_surface"));
	public static final RegistryKey<PlacedFeature> DEEDEE_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("deedee_surface"));
	// Asteroid field (void space)
	public static final RegistryKey<PlacedFeature> ASTEROID_FIELD = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("asteroid_field"));
	public static final RegistryKey<PlacedFeature> SATURN_RINGS_FIELD = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("saturn_rings_field"));
	// Alpha Centauri A
	public static final RegistryKey<PlacedFeature> ALPHA_CENTAURI_A_B_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_a_b_surface"));
	public static final RegistryKey<PlacedFeature> ALPHA_CENTAURI_A_C_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_a_c_surface"));
	public static final RegistryKey<PlacedFeature> ALPHA_CENTAURI_A_D_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_a_d_surface"));
	// Alpha Centauri B
	public static final RegistryKey<PlacedFeature> ALPHA_CENTAURI_B_B_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_b_b_surface"));
	public static final RegistryKey<PlacedFeature> ALPHA_CENTAURI_B_C_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_b_c_surface"));
	// Proxima Centauri + Alpha Centauri resources (2.1)
	public static final RegistryKey<PlacedFeature> PROXIMA_B_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("proxima_b_surface"));
	public static final RegistryKey<PlacedFeature> PROXIMA_D_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("proxima_d_surface"));
	public static final RegistryKey<PlacedFeature> PROXIMA_C_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("proxima_c_surface"));
	public static final RegistryKey<PlacedFeature> PROXIMA_B_ANOMALY_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("proxima_b_anomaly_ore"));
	public static final RegistryKey<PlacedFeature> PROXIMA_D_SLAG_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("proxima_d_slag_ore"));
	public static final RegistryKey<PlacedFeature> PROXIMA_C_DARK_ICE_ORE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("proxima_c_dark_ice_ore"));
	public static final RegistryKey<PlacedFeature> BARNARD_B_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("barnard_b_surface"));
	public static final RegistryKey<PlacedFeature> BARNARD_C_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("barnard_c_surface"));
	public static final RegistryKey<PlacedFeature> BARNARD_D_SURFACE = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("barnard_d_surface"));
	public static final RegistryKey<PlacedFeature> AC_A_B_VERDANT_VEIN = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_a_b_verdant_vein"));
	public static final RegistryKey<PlacedFeature> AC_A_C_SOLAR_VEIN = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_a_c_solar_vein"));
	public static final RegistryKey<PlacedFeature> AC_A_D_FROST_VEIN = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_a_d_frost_vein"));
	public static final RegistryKey<PlacedFeature> AC_B_B_OXIDE_VEIN = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_b_b_oxide_vein"));
	public static final RegistryKey<PlacedFeature> AC_B_C_SCORCHED_VEIN = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticubeMod.id("alpha_centauri_b_c_scorched_vein"));

	public static Feature<DefaultFeatureConfig> MOON_CRATER_FEATURE;
	public static Feature<DefaultFeatureConfig> MOON_CRACK_FEATURE;
	public static Feature<DefaultFeatureConfig> MOON_PLATEAU_FEATURE;
	public static Feature<DefaultFeatureConfig> MOON_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> MOON_RUIN_FEATURE;
	public static Feature<DefaultFeatureConfig> MARS_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> VENUS_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> VENUS_CALDERA_FEATURE;
	public static Feature<DefaultFeatureConfig> VENUS_RIDGE_FEATURE;
	public static Feature<DefaultFeatureConfig> MERCURY_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> MERCURY_CRATER_FEATURE;
	// Jupiter Moons
	public static Feature<DefaultFeatureConfig> IO_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> IO_VOLCANIC_RELIEF_FEATURE;
	public static Feature<DefaultFeatureConfig> EUROPA_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> EUROPA_DOUBLE_RIDGE_FEATURE;
	// Saturn Moons
	public static Feature<DefaultFeatureConfig> TITAN_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> ENCELADUS_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> ENCELADUS_CRYOVOLCANO_FEATURE;
	public static Feature<DefaultFeatureConfig> ENCELADUS_ICE_CRYSTAL_CLUSTER_FEATURE;
	public static Feature<DefaultFeatureConfig> IAPETUS_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> IAPETUS_RIDGE_FEATURE;
	public static Feature<DefaultFeatureConfig> PHOBOS_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> PHOBOS_CRATER_FEATURE;
	public static Feature<DefaultFeatureConfig> PHOBOS_STICKNEY_FEATURE;
	public static Feature<DefaultFeatureConfig> DEIMOS_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> DEIMOS_CRATER_FEATURE;
	// Uranus Moons
	public static Feature<DefaultFeatureConfig> MIRANDA_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> ARIEL_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> UMBRIEL_SURFACE_FEATURE;
	// Neptune Moons
	public static Feature<DefaultFeatureConfig> TRITON_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> TRITON_GEYSER_FEATURE;
	public static Feature<DefaultFeatureConfig> NEREID_SURFACE_FEATURE;
	// Dwarf Planets
	public static Feature<DefaultFeatureConfig> PLUTO_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> CERES_SURFACE_FEATURE;
	// Additional Jupiter Moons
	public static Feature<DefaultFeatureConfig> GANYMEDE_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> GANYMEDE_RELIEF_FEATURE;
	public static Feature<DefaultFeatureConfig> CALLISTO_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> CALLISTO_RELIEF_FEATURE;
	// Additional Saturn Moons
	public static Feature<DefaultFeatureConfig> RHEA_SURFACE_FEATURE;
	// Additional Uranus Moons
	public static Feature<DefaultFeatureConfig> OBERON_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> TITANIA_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> DEEDEE_SURFACE_FEATURE;
	// Asteroid field
	public static Feature<DefaultFeatureConfig> ASTEROID_FIELD_FEATURE;
	public static Feature<DefaultFeatureConfig> SATURN_RINGS_FIELD_FEATURE;
	public static Feature<DefaultFeatureConfig> CAVE_OIL_FEATURE;
	public static Feature<DefaultFeatureConfig> SURFACE_OIL_SEEP_FEATURE;
	// Alpha Centauri A
	public static Feature<DefaultFeatureConfig> ALPHA_CENTAURI_A_B_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> ALPHA_CENTAURI_A_C_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> ALPHA_CENTAURI_A_D_SURFACE_FEATURE;
	// Alpha Centauri B
	public static Feature<DefaultFeatureConfig> ALPHA_CENTAURI_B_B_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> ALPHA_CENTAURI_B_C_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> PROXIMA_B_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> PROXIMA_D_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> PROXIMA_C_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> BARNARD_B_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> BARNARD_C_SURFACE_FEATURE;
	public static Feature<DefaultFeatureConfig> BARNARD_D_SURFACE_FEATURE;

	public static void register() {
		MOON_CRATER_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("moon_crater"), new MoonCraterFeature(DefaultFeatureConfig.CODEC));
		MOON_CRACK_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("moon_crack"), new MoonCrackFeature(DefaultFeatureConfig.CODEC));
		MOON_PLATEAU_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("moon_plateau"), new MoonPlateauFeature(DefaultFeatureConfig.CODEC));
		MOON_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("moon_surface_replace"), new MoonSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		MOON_RUIN_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("moon_ruin"), new MoonRuinFeature(DefaultFeatureConfig.CODEC));
		MARS_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("mars_surface_replace"), new MarsSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		VENUS_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("venus_surface_replace"), new VenusSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		VENUS_CALDERA_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("venus_caldera"), new VenusCalderaFeature(DefaultFeatureConfig.CODEC));
		VENUS_RIDGE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("venus_ridge"), new VenusRidgeFeature(DefaultFeatureConfig.CODEC));
		MERCURY_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("mercury_surface_replace"), new MercurySurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		MERCURY_CRATER_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("mercury_crater"), new MercuryCraterFeature(DefaultFeatureConfig.CODEC));
		// Jupiter Moons
		IO_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("io_surface_replace"), new IoSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		IO_VOLCANIC_RELIEF_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("io_volcanic_relief"), new IoVolcanicReliefFeature(DefaultFeatureConfig.CODEC));
		EUROPA_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("europa_surface_replace"), new EuropaSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		EUROPA_DOUBLE_RIDGE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("europa_double_ridge"), new EuropaDoubleRidgeFeature(DefaultFeatureConfig.CODEC));
		// Saturn Moons
		TITAN_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("titan_surface_replace"), new TitanSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		ENCELADUS_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("enceladus_surface_replace"), new EnceladusSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		ENCELADUS_CRYOVOLCANO_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("enceladus_cryovolcano"), new EnceladusCryovolcanoFeature(DefaultFeatureConfig.CODEC));
		ENCELADUS_ICE_CRYSTAL_CLUSTER_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("enceladus_ice_crystal_cluster"), new EnceladusIceCrystalClusterFeature(DefaultFeatureConfig.CODEC));
		IAPETUS_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("iapetus_surface_replace"), new IapetusSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		IAPETUS_RIDGE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("iapetus_ridge"), new IapetusRidgeFeature(DefaultFeatureConfig.CODEC));
		PHOBOS_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("phobos_surface_replace"), new PhobosSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		PHOBOS_CRATER_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("phobos_crater"), new PhobosCraterFeature(DefaultFeatureConfig.CODEC));
		PHOBOS_STICKNEY_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("phobos_stickney"), new PhobosStickneyFeature(DefaultFeatureConfig.CODEC));
		DEIMOS_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("deimos_surface_replace"), new DeimosSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		DEIMOS_CRATER_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("deimos_crater"), new DeimosCraterFeature(DefaultFeatureConfig.CODEC));
		// Uranus Moons
		MIRANDA_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("miranda_surface_replace"), new MirandaSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		ARIEL_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("ariel_surface_replace"), new ArielSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		UMBRIEL_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("umbriel_surface_replace"), new UmbrielSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		// Neptune Moons
		TRITON_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("triton_surface_replace"), new TritonSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		TRITON_GEYSER_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("triton_geyser"), new TritonGeyserFeature(DefaultFeatureConfig.CODEC));
		NEREID_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("nereid_surface_replace"), new NereidSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		// Dwarf Planets
		PLUTO_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("pluto_surface_replace"), new PlutoSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		CERES_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("ceres_surface_replace"), new CeresSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		// Additional Jupiter Moons
		GANYMEDE_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("ganymede_surface_replace"), new GanymedeSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		GANYMEDE_RELIEF_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("ganymede_relief"), new GanymedeReliefFeature(DefaultFeatureConfig.CODEC));
		CALLISTO_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("callisto_surface_replace"), new CallistoSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		CALLISTO_RELIEF_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("callisto_relief"), new CallistoReliefFeature(DefaultFeatureConfig.CODEC));
		// Additional Saturn Moons
		RHEA_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("rhea_surface_replace"), new RheaSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		// Additional Uranus Moons
		OBERON_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("oberon_surface_replace"), new OberonSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		TITANIA_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("titania_surface_replace"), new TitaniaSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		DEEDEE_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("deedee_surface_replace"), new DeedeeSurfaceReplaceFeature(DefaultFeatureConfig.CODEC));
		// Asteroid field
		ASTEROID_FIELD_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("asteroid_field"), new AsteroidFieldFeature(DefaultFeatureConfig.CODEC));
		SATURN_RINGS_FIELD_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("saturn_rings_field"), new SaturnRingsFieldFeature(DefaultFeatureConfig.CODEC));
		CAVE_OIL_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("cave_oil"), new CaveOilFeature(DefaultFeatureConfig.CODEC));
		SURFACE_OIL_SEEP_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("surface_oil_seep"), new SurfaceOilSeepFeature(DefaultFeatureConfig.CODEC));
		// Alpha Centauri A
		ALPHA_CENTAURI_A_B_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("alpha_centauri_a_b_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::centauriAB));
		ALPHA_CENTAURI_A_C_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("alpha_centauri_a_c_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::centauriAC));
		ALPHA_CENTAURI_A_D_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("alpha_centauri_a_d_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::centauriAD));
		// Alpha Centauri B
		ALPHA_CENTAURI_B_B_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("alpha_centauri_b_b_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::centauriBB));
		ALPHA_CENTAURI_B_C_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("alpha_centauri_b_c_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::centauriBC));
		// Proxima Centauri (2.1)
		PROXIMA_B_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("proxima_b_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::proximaB));
		PROXIMA_D_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("proxima_d_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::proximaD));
		PROXIMA_C_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("proxima_c_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::proximaC));
		BARNARD_B_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("barnard_b_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::barnardB));
		BARNARD_C_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("barnard_c_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::barnardC));
		BARNARD_D_SURFACE_FEATURE = Registry.register(Registries.FEATURE, GalacticubeMod.id("barnard_d_surface_replace"), new ru.galacticube.worldgen.feature.PlanetSurfaceFeature(DefaultFeatureConfig.CODEC, ru.galacticube.worldgen.feature.PlanetSurfaceFeature::barnardD));

		// Overworld cave crude-oil deposits
		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Feature.UNDERGROUND_DECORATION,
				CAVE_OIL
		);
		// Surface tar pits / seeps (deserts, badlands, swamps — easy to find)
		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Feature.LAKES,
				SURFACE_OIL_SEEP
		);

		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MOON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MOON_CRATERS
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MOON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MOON_PLATEAUS
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MOON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MOON_CRACKS
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MOON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MOON_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MOON_BIOME),
				GenerationStep.Feature.UNDERGROUND_ORES,
				LUNAR_IRON_ORE
		);
		addGlobalOres(MOON_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MARS_BIOME, MARS_ICE_SPIKES_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MARS_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MARS_BIOME, MARS_ICE_SPIKES_BIOME),
				GenerationStep.Feature.UNDERGROUND_ORES,
				MARS_IRON_ORE
		);
		// Martian shrub spawn is commented out in MarsSurfaceReplaceFeature.
		addGlobalOres(MARS_BIOME);
		addGlobalOres(MARS_ICE_SPIKES_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(VENUS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				VENUS_SURFACE
		);
		// After surface replace (same step, later registration order)
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(VENUS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				VENUS_CALDERAS
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(VENUS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				VENUS_RIDGES
		);
		addGlobalOres(VENUS_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MERCURY_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MERCURY_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MERCURY_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MERCURY_CRATERS
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MERCURY_BIOME),
				GenerationStep.Feature.UNDERGROUND_ORES,
				TURQUOISE_ORE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MERCURY_BIOME),
				GenerationStep.Feature.UNDERGROUND_ORES,
				SOLAR_CRYSTAL_ORE
		);
		addGlobalOres(MERCURY_BIOME);
		// Jupiter Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(IO_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				IO_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(IO_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				IO_VOLCANIC_RELIEF
		);
		addGlobalOres(IO_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(EUROPA_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				EUROPA_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(EUROPA_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				EUROPA_DOUBLE_RIDGES
		);
		addGlobalOres(EUROPA_BIOME);
		// Saturn Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(TITAN_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				TITAN_SURFACE
		);
		addGlobalOres(TITAN_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ENCELADUS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ENCELADUS_SURFACE
		);
		// After ice shell exists — otherwise cones float on the pre-replace heightmap
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ENCELADUS_BIOME),
				GenerationStep.Feature.VEGETAL_DECORATION,
				ENCELADUS_CRYOVOLCANO
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ENCELADUS_BIOME),
				GenerationStep.Feature.UNDERGROUND_ORES,
				ENCELADUS_ICE_CRYSTAL_ORE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ENCELADUS_BIOME),
				GenerationStep.Feature.VEGETAL_DECORATION,
				ENCELADUS_ICE_CRYSTAL_CLUSTER
		);
		addGlobalOres(ENCELADUS_BIOME);
		// Uranus Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(MIRANDA_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				MIRANDA_SURFACE
		);
		addGlobalOres(MIRANDA_BIOME);
		// LOCAL_MODIFICATIONS runs BEFORE underground ores so ariel_stone exists for planet ores
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ARIEL_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ARIEL_SURFACE
		);
		addPlanetOresOnly(ARIEL_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(UMBRIEL_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				UMBRIEL_SURFACE
		);
		addPlanetOresOnly(UMBRIEL_BIOME);
		// Neptune Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(TRITON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				TRITON_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(TRITON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				TRITON_GEYSER
		);
		addGlobalOres(TRITON_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(NEREID_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				NEREID_SURFACE
		);
		addGlobalOres(NEREID_BIOME);
		// Dwarf Planets
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(PLUTO_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				PLUTO_SURFACE
		);
		addGlobalOres(PLUTO_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(CERES_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				CERES_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(CERES_BIOME),
				GenerationStep.Feature.UNDERGROUND_ORES,
				CERES_SALT_ORE
		);
		addGlobalOres(CERES_BIOME);
		// Additional Jupiter Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(GANYMEDE_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				GANYMEDE_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(GANYMEDE_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				GANYMEDE_RELIEF
		);
		addGlobalOres(GANYMEDE_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(CALLISTO_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				CALLISTO_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(CALLISTO_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				CALLISTO_RELIEF
		);
		addGlobalOres(CALLISTO_BIOME);
		// Additional Saturn Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(RHEA_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				RHEA_SURFACE
		);
		addGlobalOres(RHEA_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(IAPETUS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				IAPETUS_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(IAPETUS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				IAPETUS_RIDGE
		);
		addGlobalOres(IAPETUS_BIOME);
		// Mars moons — Phobos & Deimos
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(PHOBOS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				PHOBOS_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(PHOBOS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				PHOBOS_CRATERS
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(PHOBOS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				PHOBOS_STICKNEY
		);
		addGlobalOres(PHOBOS_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(DEIMOS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				DEIMOS_SURFACE
		);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(DEIMOS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				DEIMOS_CRATERS
		);
		addGlobalOres(DEIMOS_BIOME);
		// Additional Uranus Moons
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(OBERON_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				OBERON_SURFACE
		);
		addPlanetOresOnly(OBERON_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(TITANIA_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				TITANIA_SURFACE
		);
		addPlanetOresOnly(TITANIA_BIOME);
		// DeeDee — grass + water surface (92 AU), ores in deedee_stone
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(DEEDEE_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				DEEDEE_SURFACE
		);
		addPlanetOresOnly(DEEDEE_BIOME);
		// Asteroid Belt: Ad Astra–style void + floating rocks (ores inside AsteroidFieldFeature)
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ASTEROID_BELT_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ASTEROID_FIELD
		);
		addGlobalOres(ASTEROID_BELT_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(SATURN_RINGS_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				SATURN_RINGS_FIELD
		);
		addGlobalOres(SATURN_RINGS_BIOME);
		// Alpha Centauri A
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ALPHA_CENTAURI_A_B_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ALPHA_CENTAURI_A_B_SURFACE
		);
		addGlobalOres(ALPHA_CENTAURI_A_B_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ALPHA_CENTAURI_A_C_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ALPHA_CENTAURI_A_C_SURFACE
		);
		addGlobalOres(ALPHA_CENTAURI_A_C_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ALPHA_CENTAURI_A_D_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ALPHA_CENTAURI_A_D_SURFACE
		);
		addGlobalOres(ALPHA_CENTAURI_A_D_BIOME);
		// Alpha Centauri B
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ALPHA_CENTAURI_B_B_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ALPHA_CENTAURI_B_B_SURFACE
		);
		addGlobalOres(ALPHA_CENTAURI_B_B_BIOME);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(ALPHA_CENTAURI_B_C_BIOME),
				GenerationStep.Feature.LOCAL_MODIFICATIONS,
				ALPHA_CENTAURI_B_C_SURFACE
		);
		addGlobalOres(ALPHA_CENTAURI_B_C_BIOME);
		// Proxima Centauri (2.1)
		addWorld(PROXIMA_B_BIOME, PROXIMA_B_SURFACE, PROXIMA_B_ANOMALY_ORE);
		addWorld(PROXIMA_D_BIOME, PROXIMA_D_SURFACE, PROXIMA_D_SLAG_ORE);
		addWorld(PROXIMA_C_BIOME, PROXIMA_C_SURFACE, PROXIMA_C_DARK_ICE_ORE);
		// Alpha Centauri unique resource veins (2.1)
		addUnderground(ALPHA_CENTAURI_A_B_BIOME, AC_A_B_VERDANT_VEIN);
		addUnderground(ALPHA_CENTAURI_A_C_BIOME, AC_A_C_SOLAR_VEIN);
		addUnderground(ALPHA_CENTAURI_A_D_BIOME, AC_A_D_FROST_VEIN);
		addUnderground(ALPHA_CENTAURI_B_B_BIOME, AC_B_B_OXIDE_VEIN);
		addUnderground(ALPHA_CENTAURI_B_C_BIOME, AC_B_C_SCORCHED_VEIN);

		// Real exoplanets: add custom ores (and any other future features) to their fixed biomes
		addGlobalOres(KEPLER_22B_BIOME);
		addGlobalOres(KEPLER_138B_BIOME);
		addGlobalOres(KEPLER_138C_BIOME);
		addGlobalOres(KEPLER_138D_BIOME);
		addGlobalOres(K2_18B_BIOME);
		addGlobalOres(K2_18C_BIOME);
		addGlobalOres(GJ_1214B_BIOME);
		addGlobalOres(TOI_1452B_BIOME);

		// Barnard's Star rocky worlds
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(BARNARD_B_BIOME), GenerationStep.Feature.LOCAL_MODIFICATIONS, BARNARD_B_SURFACE);
		addGlobalOres(BARNARD_B_BIOME);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(BARNARD_C_BIOME), GenerationStep.Feature.LOCAL_MODIFICATIONS, BARNARD_C_SURFACE);
		addGlobalOres(BARNARD_C_BIOME);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(BARNARD_D_BIOME), GenerationStep.Feature.LOCAL_MODIFICATIONS, BARNARD_D_SURFACE);
		addGlobalOres(BARNARD_D_BIOME);

		// Fictional system K2V: ensure at least our mod ores exist even if biome uses overworld settings
		addGlobalOres(K2V_B_BIOME);
		addGlobalOres(K2V_C_BIOME);
		addGlobalOres(K2V_D_E_BIOME);
	}

	/**
	 * Planet-variant ores only. Do NOT add legacy {@code uranium_ore}/{@code nickel_ore}/
	 * {@code titanium_ore} — those replace planet stone with the generic block and win over
	 * pluto_uranium_ore etc. Surface replace must run in {@code LOCAL_MODIFICATIONS}
	 * (before {@code UNDERGROUND_ORES}) so planet_stone exists when these place.
	 */
	private static void addGlobalOres(RegistryKey<Biome> biomeKey) {
		addPlanetOresOnly(biomeKey);
	}

	/** Surface replace (LOCAL_MODIFICATIONS, before ores) + world resource + planet ores. */
	private static void addWorld(RegistryKey<Biome> biome, RegistryKey<PlacedFeature> surface, RegistryKey<PlacedFeature> resource) {
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biome), GenerationStep.Feature.LOCAL_MODIFICATIONS, surface);
		addUnderground(biome, resource);
		addPlanetOresOnly(biome);
	}

	private static void addUnderground(RegistryKey<Biome> biome, RegistryKey<PlacedFeature> feature) {
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biome), GenerationStep.Feature.UNDERGROUND_ORES, feature);
	}

	/** Planet-specific ores only (no generic stone→uranium that bleeds wrong variants). */
	private static void addPlanetOresOnly(RegistryKey<Biome> biomeKey) {
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomeKey), GenerationStep.Feature.UNDERGROUND_ORES, PLANET_IRON_ORE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomeKey), GenerationStep.Feature.UNDERGROUND_ORES, PLANET_NICKEL_ORE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomeKey), GenerationStep.Feature.UNDERGROUND_ORES, PLANET_TITANIUM_ORE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomeKey), GenerationStep.Feature.UNDERGROUND_ORES, PLANET_URANIUM_ORE);
	}
}
