package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Io: mottled sulfur plains (yellow / orange / dark), volcanic stone layers,
 * lava crust near volcanic centers. Calderas / pillars are handled by
 * {@link IoVolcanicReliefFeature}.
 */
public class IoSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public IoSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState yellow = GCBlocks.IO_SULFUR_YELLOW.getDefaultState();
		BlockState orange = GCBlocks.IO_SULFUR_ORANGE.getDefaultState();
		BlockState dark = GCBlocks.IO_SULFUR_DARK.getDefaultState();
		BlockState dust = GCBlocks.IO_DUST.getDefaultState();
		BlockState stone = GCBlocks.IO_STONE.getDefaultState();
		BlockState basalt = GCBlocks.IO_BASALT.getDefaultState();
		BlockState lavaRock = GCBlocks.IO_LAVA_ROCK.getDefaultState();

		boolean volcanoChunk = isVolcanicCenter(startX + 8, startZ + 8);

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				boolean nearVolcano = volcanoChunk || isVolcanicCenter(x, z);
				BlockState top = pickSurfaceSulfur(x, z, random, yellow, orange, dark, dust, nearVolcano);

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
					if (depth == 0) {
						world.setBlockState(m, top, 2);
					} else if (depth <= 2) {
						world.setBlockState(m, nearVolcano && random.nextFloat() < 0.45f ? dark : dust, 2);
					} else if (depth <= 6) {
						world.setBlockState(m, nearVolcano ? lavaRock : stone, 2);
					} else if (depth <= 14) {
						world.setBlockState(m, nearVolcano && random.nextFloat() < 0.55f ? basalt : stone, 2);
					} else {
						world.setBlockState(m, basalt, 2);
					}
				}

				// Sparse cooled lava blotches on plains
				if (!nearVolcano && random.nextFloat() < 0.04f) {
					m.set(x, surfaceY, z);
					if (!world.getBlockState(m).isAir()) {
						world.setBlockState(m, lavaRock, 2);
					}
				}
			}
		}
		return true;
	}

	static boolean isVolcanicCenter(int x, int z) {
		int cellX = Math.floorDiv(x, 112);
		int cellZ = Math.floorDiv(z, 112);
		int h = Math.floorMod(cellX * 374761393 + cellZ * 668265263, 9);
		if (h != 0 && h != 3) return false;
		int lx = Math.floorMod(x, 112);
		int lz = Math.floorMod(z, 112);
		int cx = 40 + Math.floorMod(cellX * 17, 32);
		int cz = 40 + Math.floorMod(cellZ * 29, 32);
		int dx = lx - cx;
		int dz = lz - cz;
		return dx * dx + dz * dz < 28 * 28;
	}

	private static BlockState pickSurfaceSulfur(int x, int z, Random random,
			BlockState yellow, BlockState orange, BlockState dark, BlockState dust, boolean nearVolcano) {
		if (nearVolcano) {
			float f = random.nextFloat();
			if (f < 0.35f) return dark;
			if (f < 0.7f) return orange;
			return yellow;
		}
		// Stable mottling: overlapping hash bands so plains are blotchy, not uniform
		int n1 = Math.floorMod(x * 13 + z * 7, 17);
		int n2 = Math.floorMod(x / 3 - z / 2, 11);
		int n3 = Math.floorMod(x + z * 3, 23);
		if (n1 < 4 || n3 > 19) return orange;
		if (n2 < 3 || n1 > 14) return dark;
		if (n3 < 5) return dust;
		return yellow;
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA) || !s.getFluidState().isEmpty();
	}
}
