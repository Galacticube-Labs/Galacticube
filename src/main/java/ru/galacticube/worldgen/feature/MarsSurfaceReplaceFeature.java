package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.worldgen.GCWorldgen;

/**
 * Post-processes vanilla overworld noise into Mars:
 * - top 3 solid blocks → mars_dust (or snow_block in ice-spikes biome)
 * - rest of the column to bedrock → mars_stone (caves / deepslate included)
 * - strips water/lava
 * - preserves ice / packed ice / snow so vanilla ice spikes can generate after this step
 */
public class MarsSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public MarsSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();

		BlockPos.Mutable m = new BlockPos.Mutable();

		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();

		BlockState dustBlock = GCBlocks.MARS_DUST.getDefaultState();
		BlockState stoneBlock = GCBlocks.MARS_STONE.getDefaultState();
		BlockState snowSurface = Blocks.SNOW_BLOCK.getDefaultState();
		// BlockState shrub = GCBlocks.MARTIAN_SHRUB.getDefaultState();

		// int[] surfaceAirY = new int[256];

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;

				// First air above highest non-air (WORLD_SURFACE_WG)
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				// surfaceAirY[(dx << 4) | dz] = airY;
				if (airY <= bottomY + 5) continue;

				m.set(x, Math.max(airY - 1, bottomY + 1), z);
				boolean iceSpikes = isMarsIceSpikes(world.getBiome(m));

				for (int y = airY; y >= bottomY + 1; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);

					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 3);
						continue;
					}
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (isPreservedIce(s)) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					// Ice-spikes biome: snow cap so vanilla ice_spike / ice_patch can place.
					// Plains: top 3 solids → dust; deeper → mars stone.
					if (y >= airY - 3) {
						world.setBlockState(m, iceSpikes ? snowSurface : dustBlock, 3);
					} else {
						world.setBlockState(m, stoneBlock, 3);
					}
				}
			}
		}

		// Martian shrub spawn disabled.
		// // Very rare surface shrubs: ~1/40 chunks, tiny 1–3 plant cluster (never in caves)
		// if (random.nextInt(40) == 0) {
		// 	int cx = startX + random.nextInt(16);
		// 	int cz = startZ + random.nextInt(16);
		// 	int plants = 1 + random.nextInt(3); // 1–3
		// 	for (int i = 0; i < plants; i++) {
		// 		int x = cx + random.nextInt(5) - 2;
		// 		int z = cz + random.nextInt(5) - 2;
		// 		if (x < startX || x >= startX + 16 || z < startZ || z >= startZ + 16) continue;
		//
		// 		int dx = x - startX;
		// 		int dz = z - startZ;
		// 		int airY = surfaceAirY[(dx << 4) | dz];
		// 		if (airY <= bottomY + 5) continue;
		//
		// 		m.set(x, airY - 1, z);
		// 		BlockState ground = world.getBlockState(m);
		// 		if (!ground.isOf(GCBlocks.MARS_DUST) && !ground.isOf(GCBlocks.MARS_STONE)) continue;
		//
		// 		m.set(x, airY, z);
		// 		if (!world.getBlockState(m).isAir()) continue;
		// 		if (!shrub.canPlaceAt(world, m)) continue;
		//
		// 		world.setBlockState(m, shrub, 3);
		// 	}
		// }

		return true;
	}

	private static boolean isMarsIceSpikes(RegistryEntry<Biome> biome) {
		return biome.matchesKey(GCWorldgen.MARS_ICE_SPIKES_BIOME);
	}

	private static boolean isPreservedIce(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.ICE
				|| b == Blocks.PACKED_ICE
				|| b == Blocks.BLUE_ICE
				|| b == Blocks.SNOW
				|| b == Blocks.SNOW_BLOCK
				|| b == Blocks.POWDER_SNOW;
	}

	private static boolean isFluid(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.WATER || b == Blocks.LAVA;
	}
}
