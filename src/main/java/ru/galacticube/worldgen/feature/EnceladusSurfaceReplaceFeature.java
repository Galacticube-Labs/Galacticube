package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Enceladus: bright ice shell, tiger-stripe fissures, south-pole geyser fields,
 * and a sub-ice ocean (water caves under the crust).
 */
public class EnceladusSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public EnceladusSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		BlockPos.Mutable m = new BlockPos.Mutable();
		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();

		BlockState ice = GCBlocks.ENCELADUS_ICE.getDefaultState();
		BlockState packed = GCBlocks.ENCELADUS_PACKED_ICE.getDefaultState();
		BlockState frost = GCBlocks.ENCELADUS_FROST.getDefaultState();
		BlockState fissure = GCBlocks.ENCELADUS_FISSURE.getDefaultState();
		BlockState stone = GCBlocks.ENCELADUS_STONE.getDefaultState();
		BlockState dust = GCBlocks.ENCELADUS_DUST.getDefaultState();
		BlockState organic = GCBlocks.ORGANIC_ICE.getDefaultState();
		BlockState saltOre = GCBlocks.PLUME_SALT_ORE.getDefaultState();

		boolean southPole = isSouthPole(startZ + 8);

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				boolean tigerStripe = isTigerStripe(x, z);

				for (int y = surfaceY; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					if (s.isAir()) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					int depth = surfaceY - y;
					if (tigerStripe && depth <= 3) {
						world.setBlockState(m, fissure, 2);
					} else if (depth == 0) {
						world.setBlockState(m, frost, 2);
					} else if (depth <= 4) {
						world.setBlockState(m, ice, 2);
					} else if (depth <= 10) {
						world.setBlockState(m, packed, 2);
					} else if (depth <= 14) {
						world.setBlockState(m, dust, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				// Organic ice pockets near fissures
				if (tigerStripe && random.nextFloat() < 0.08f) {
					m.set(x, surfaceY - 2, z);
					world.setBlockState(m, organic, 2);
				}

				// Plume salt near south pole
				if (southPole && random.nextFloat() < 0.04f) {
					m.set(x, surfaceY - 3 - random.nextInt(4), z);
					BlockState below = world.getBlockState(m);
					if (below.isOf(GCBlocks.ENCELADUS_STONE) || below.isOf(GCBlocks.ENCELADUS_PACKED_ICE)) {
						world.setBlockState(m, saltOre, 2);
					}
				}

				// Sub-ice ocean pocket
				if (random.nextInt(36) == 0) {
					carveSubIceOcean(world, m, x, z, surfaceY, bottomY, random, stone);
				}
			}
		}
		return true;
	}

	/** Tiger stripes — parallel fissure bands along Z. */
	public static boolean isTigerStripe(int x, int z) {
		int band = Math.floorMod(z + x / 8, 48);
		return band < 3 || band > 45;
	}

	/** Approximate south polar region by world Z. */
	public static boolean isSouthPole(int z) {
		int band = Math.floorMod(z, 4096);
		return band > 3600;
	}

	private static void carveSubIceOcean(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int surfaceY, int bottomY, Random random, BlockState stoneFloor) {
		int cy = MathHelper.clamp(surfaceY - 18 - random.nextInt(30), bottomY + 10, surfaceY - 12);
		int r = 3 + random.nextInt(3);
		for (int dx = -r; dx <= r; dx++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dz = -r; dz <= r; dz++) {
					if (dx * dx + dy * dy + dz * dz > r * r) continue;
					m.set(x + dx, cy + dy, z + dz);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK) || s.isAir()) continue;
					if (dy < -r + 1) {
						world.setBlockState(m, stoneFloor, 2);
					} else {
						world.setBlockState(m, Blocks.WATER.getDefaultState(), 2);
					}
				}
			}
		}
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA) || !s.getFluidState().isEmpty();
	}
}
