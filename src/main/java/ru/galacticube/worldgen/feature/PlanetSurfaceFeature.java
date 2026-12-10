package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.ProximaContent;

import java.util.function.Supplier;

/**
 * Surface-replace feature for the 2.1 worlds. One class, one {@link PlanetSurfaceEngine.Profile} per world
 * (Proxima b/d/c + the five Alpha Centauri planets).
 */
public class PlanetSurfaceFeature extends Feature<DefaultFeatureConfig> {
	private final Supplier<PlanetSurfaceEngine.Profile> profileSupplier;
	private PlanetSurfaceEngine.Profile profile;

	public PlanetSurfaceFeature(Codec<DefaultFeatureConfig> codec, Supplier<PlanetSurfaceEngine.Profile> profile) {
		super(codec);
		this.profileSupplier = profile;
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		if (profile == null) profile = profileSupplier.get();
		return PlanetSurfaceEngine.apply(context.getWorld(), context.getOrigin(), profile);
	}

	// ------------------------------------------------------------------ profiles

	private static PlanetSurfaceEngine.Profile p(net.minecraft.block.Block stone, net.minecraft.block.Block dust,
			net.minecraft.block.Block patch, float thr, net.minecraft.block.Block floor,
			net.minecraft.block.Block spire, int spireChance,
			int craterChance, int rMin, int rMax, int depth, int undulate, int ridge, int seed) {
		return new PlanetSurfaceEngine.Profile(
				stone.getDefaultState(), dust.getDefaultState(),
				patch == null ? null : patch.getDefaultState(), thr,
				floor == null ? null : floor.getDefaultState(),
				spire == null ? null : spire.getDefaultState(), spireChance,
				craterChance, rMin, rMax, depth, undulate, ridge, seed);
	}

	public static PlanetSurfaceEngine.Profile proximaB() {
		return p(ProximaContent.PROXIMA_B_STONE, ProximaContent.PROXIMA_B_DUST,
				ProximaContent.PROXIMA_B_ANOMALY, 0.78f, null,
				ProximaContent.PROXIMA_B_ANOMALY, 3,
				6, 5, 12, 6, 3, 3, 2101);
	}

	public static PlanetSurfaceEngine.Profile proximaD() {
		return p(ProximaContent.PROXIMA_D_STONE, ProximaContent.PROXIMA_D_DUST,
				ProximaContent.PROXIMA_D_SLAG, 0.70f, ProximaContent.PROXIMA_D_SLAG,
				ProximaContent.PROXIMA_D_SLAG, 2,
				9, 4, 9, 5, 2, 4, 2102);
	}

	public static PlanetSurfaceEngine.Profile proximaC() {
		return p(ProximaContent.PROXIMA_C_STONE, ProximaContent.PROXIMA_C_DUST,
				ProximaContent.PROXIMA_C_ICE, 0.52f, ProximaContent.PROXIMA_C_DARK_ICE,
				ProximaContent.PROXIMA_C_DARK_ICE, 3,
				5, 6, 13, 7, 3, 2, 2103);
	}

	/** Habitable A b — terrain + sparse verdant patches (not ore carpet). */
	public static PlanetSurfaceEngine.Profile centauriAB() {
		return p(GCBlocks.ALPHA_CENTAURI_A_B_STONE, GCBlocks.ALPHA_CENTAURI_A_B_DUST,
				ProximaContent.AC_A_B_VERDANT_VEIN, 0.86f, null,
				ProximaContent.AC_A_B_VERDANT_VEIN, 1,
				6, 5, 11, 5, 5, 3, 2201);
	}

	/** Hot A c — ridges/craters; rare solar-glass flecks. */
	public static PlanetSurfaceEngine.Profile centauriAC() {
		return p(GCBlocks.ALPHA_CENTAURI_A_C_STONE, GCBlocks.ALPHA_CENTAURI_A_C_DUST,
				ProximaContent.AC_A_C_SOLAR_VEIN, 0.87f, null,
				ProximaContent.AC_A_C_SOLAR_VEIN, 1,
				9, 4, 10, 5, 3, 5, 2202);
	}

	/** Cold A d — sparse frost, deep craters, icy ridges. */
	public static PlanetSurfaceEngine.Profile centauriAD() {
		return p(GCBlocks.ALPHA_CENTAURI_A_D_STONE, GCBlocks.ALPHA_CENTAURI_A_D_DUST,
				ProximaContent.AC_A_D_FROST_VEIN, 0.90f, null,
				ProximaContent.AC_A_D_FROST_VEIN, 1,
				7, 6, 13, 7, 4, 5, 2203);
	}

	/** Toliman B b — oxide flecks, moderate craters. */
	public static PlanetSurfaceEngine.Profile centauriBB() {
		return p(GCBlocks.ALPHA_CENTAURI_B_B_STONE, GCBlocks.ALPHA_CENTAURI_B_B_DUST,
				ProximaContent.AC_B_B_OXIDE_VEIN, 0.86f, null,
				ProximaContent.AC_B_B_OXIDE_VEIN, 1,
				6, 5, 11, 5, 5, 3, 2204);
	}

	/** Scorched B c — cratered; rare scorched flecks. */
	public static PlanetSurfaceEngine.Profile centauriBC() {
		return p(GCBlocks.ALPHA_CENTAURI_B_C_STONE, GCBlocks.ALPHA_CENTAURI_B_C_DUST,
				ProximaContent.AC_B_C_SCORCHED_VEIN, 0.88f, null,
				ProximaContent.AC_B_C_SCORCHED_VEIN, 1,
				10, 4, 12, 6, 3, 6, 2205);
	}

	/** Barnard's Star b — hot tidally locked rocky. */
	public static PlanetSurfaceEngine.Profile barnardB() {
		return p(GCBlocks.BARNARD_B_STONE, GCBlocks.BARNARD_B_DUST,
				null, 0.90f, null,
				GCBlocks.BARNARD_B_STONE, 2,
				9, 4, 10, 5, 2, 4, 2501);
	}

	/** Barnard's Star c — cooler rocky temperate belt. */
	public static PlanetSurfaceEngine.Profile barnardC() {
		return p(GCBlocks.BARNARD_C_STONE, GCBlocks.BARNARD_C_DUST,
				null, 0.88f, null,
				GCBlocks.BARNARD_C_STONE, 1,
				6, 5, 11, 5, 4, 3, 2502);
	}

	/** Barnard's Star d — cold outer ice-rock. */
	public static PlanetSurfaceEngine.Profile barnardD() {
		return p(GCBlocks.BARNARD_D_STONE, GCBlocks.BARNARD_D_DUST,
				GCBlocks.BARNARD_D_ICE, 0.55f, GCBlocks.BARNARD_D_ICE,
				GCBlocks.BARNARD_D_ICE, 2,
				5, 6, 12, 7, 3, 2, 2503);
	}
}
