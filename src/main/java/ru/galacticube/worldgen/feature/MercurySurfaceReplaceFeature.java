package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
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
 * Mercury surface: gray-brown dust/stone to bedrock, fluid strip, polar ice pockets,
 * and sparse underground cave bubbles.
 */
public class MercurySurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public MercurySurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState dust = GCBlocks.MERCURY_DUST.getDefaultState();
		BlockState stone = GCBlocks.MERCURY_STONE.getDefaultState();
		BlockState ice = GCBlocks.MERCURY_ICE.getDefaultState();

		boolean polarBand = isPolarBand(startX + 8, startZ + 8);

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;

				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				// Full-column replace like Mars (caves included)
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
					if (depth <= 2) {
						world.setBlockState(m, dust, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				// Polar permanently-shadowed ice: low floors + polar band
				if (polarBand && random.nextFloat() < 0.12f) {
					int iceY = surfaceY - 1;
					m.set(x, iceY, z);
					if (!world.getBlockState(m).isAir()) {
						world.setBlockState(m, ice, 2);
						if (random.nextFloat() < 0.35f) {
							m.set(x, iceY - 1, z);
							if (!world.getBlockState(m).isAir() && !world.getBlockState(m).isOf(Blocks.BEDROCK)) {
								world.setBlockState(m, ice, 2);
							}
						}
					}
				}

				// Rare underground cave bubble
				if (random.nextInt(48) == 0) {
					carveCaveBubble(world, m, x, z, surfaceY, bottomY, random);
				}
			}
		}
		return true;
	}

	/** Rough polar belts by world Z (Mercury has no real poles in MC — use latitude bands). */
	public static boolean isPolarBand(int x, int z) {
		int band = Math.floorMod(z, 4096);
		return band < 380 || band > 3716;
	}

	private static void carveCaveBubble(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int surfaceY, int bottomY, Random random) {
		int cx = x;
		int cz = z;
		int cy = MathHelper.clamp(surfaceY - 12 - random.nextInt(40), bottomY + 8, surfaceY - 8);
		int r = 2 + random.nextInt(3);
		for (int dx = -r; dx <= r; dx++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dz = -r; dz <= r; dz++) {
					if (dx * dx + dy * dy + dz * dz > r * r) continue;
					m.set(cx + dx, cy + dy, cz + dz);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK) || s.isAir()) continue;
					if (s.isOf(GCBlocks.MERCURY_STONE) || s.isOf(GCBlocks.MERCURY_DUST)
							|| s.isOf(Blocks.STONE) || s.isOf(Blocks.DEEPSLATE)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}
			}
		}
	}

	private static boolean isFluid(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.WATER || b == Blocks.LAVA;
	}
}
