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
 * Titan: dusty crust, tholin patches, liquid methane lake basins / rivers, low hills.
 */
public class TitanSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public TitanSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState dust = GCBlocks.TITAN_DUST.getDefaultState();
		BlockState stone = GCBlocks.TITAN_STONE.getDefaultState();
		BlockState tholins = GCBlocks.TITAN_THOLINS.getDefaultState();
		BlockState methane = GCBlocks.METHANE_LAKE.getDefaultState();
		BlockState methaneIce = GCBlocks.METHANE_ICE.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				boolean lakeCell = isLakeBasin(x, z);
				boolean river = isRiver(x, z);
				boolean hill = isHill(x, z);

				for (int y = surfaceY; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (!s.getFluidState().isEmpty()) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					if (s.isAir()) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					int depth = surfaceY - y;
					if (depth <= 2) {
						world.setBlockState(m, random.nextFloat() < 0.12f ? tholins : dust, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				if (lakeCell) {
					int depth = 2 + (Math.floorMod(x * 13 + z * 7, 3));
					// Ice bed
					m.set(x, surfaceY - depth - 1, z);
					world.setBlockState(m, methaneIce, 2);
					// Liquid methane column (source blocks)
					for (int d = 0; d <= depth; d++) {
						m.set(x, surfaceY - d, z);
						world.setBlockState(m, methane, 2);
					}
				} else if (river) {
					m.set(x, surfaceY - 1, z);
					world.setBlockState(m, methaneIce, 2);
					m.set(x, surfaceY, z);
					world.setBlockState(m, methane, 2);
				}

				if (hill && !lakeCell && !river) {
					int h = 3 + Math.floorMod(x + z, 5);
					for (int dy = 1; dy <= h; dy++) {
						m.set(x, surfaceY + dy, z);
						world.setBlockState(m, dy < h ? stone : dust, 2);
					}
				}
			}
		}
		return true;
	}

	private static boolean isLakeBasin(int x, int z) {
		double n = Math.sin(x * 0.035) * Math.cos(z * 0.03) + Math.sin((x + z) * 0.02);
		return n > 0.72;
	}

	private static boolean isRiver(int x, int z) {
		int v = Math.floorMod((int) (x * 0.7 + Math.sin(z * 0.05) * 12), 40);
		return v == 0 || v == 1;
	}

	private static boolean isHill(int x, int z) {
		double n = Math.sin(x * 0.05) + Math.cos(z * 0.05);
		return n > 1.25;
	}
}
