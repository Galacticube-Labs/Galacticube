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
 * Callisto: dark ancient crust with sparse bright ice patches.
 * Craters, ejecta, and multi-ring basins are handled by {@link CallistoReliefFeature}.
 */
public class CallistoSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public CallistoSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState crust = GCBlocks.CALLISTO_DARK_CRUST.getDefaultState();
		BlockState ice = GCBlocks.CALLISTO_ICE.getDefaultState();
		BlockState frost = GCBlocks.CALLISTO_FROST.getDefaultState();
		BlockState stone = GCBlocks.CALLISTO_STONE.getDefaultState();
		BlockState ejecta = GCBlocks.CALLISTO_EJECTA.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int topAir = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (topAir <= bottomY + 5) continue;

				// Dig to first solid with collision — skip floating debris / plants
				int solidY = topAir - 1;
				m.set(x, solidY, z);
				for (int i = 0; i < 16 && m.getY() > bottomY + 4; i++) {
					BlockState cur = world.getBlockState(m);
					if (!cur.isAir() && !cur.getCollisionShape(world, m).isEmpty()) {
						solidY = m.getY();
						break;
					}
					m.setY(m.getY() - 1);
				}

				boolean icePatch = isIcePatch(x, z);
				boolean nearBasin = isMultiRingBasin(x, z);

				for (int y = solidY; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					if (s.isAir()) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					int depth = solidY - y;
					if (icePatch) {
						if (depth == 0) {
							world.setBlockState(m, random.nextFloat() < 0.4f ? frost : ice, 2);
						} else if (depth <= 3) {
							world.setBlockState(m, ice, 2);
						} else {
							world.setBlockState(m, stone, 2);
						}
					} else {
						if (depth == 0) {
							world.setBlockState(m, nearBasin && random.nextFloat() < 0.08f ? ejecta : crust, 2);
						} else if (depth <= 4) {
							world.setBlockState(m, crust, 2);
						} else {
							world.setBlockState(m, stone, 2);
						}
					}
				}
			}
		}
		CallistoReliefFeature.removeFloating(world, startX, startZ, bottomY);
		CallistoReliefFeature.removeFloating(world, startX, startZ, bottomY);
		return true;
	}

	/** Sparse bright ice fields on the dark crust. */
	public static boolean isIcePatch(int x, int z) {
		int cellX = Math.floorDiv(x, 80);
		int cellZ = Math.floorDiv(z, 80);
		int h = Math.floorMod(cellX * 374761393 + cellZ * 668265263, 11);
		if (h != 0 && h != 4) return false;
		int lx = Math.floorMod(x, 80);
		int lz = Math.floorMod(z, 80);
		int cx = 28 + Math.floorMod(cellX * 13, 24);
		int cz = 28 + Math.floorMod(cellZ * 19, 24);
		int dx = lx - cx;
		int dz = lz - cz;
		return dx * dx + dz * dz < 18 * 18;
	}

	/** Large multi-ring basin centers (very sparse). */
	public static boolean isMultiRingBasin(int x, int z) {
		int cellX = Math.floorDiv(x, 256);
		int cellZ = Math.floorDiv(z, 256);
		int h = Math.floorMod(cellX * 374761393 + cellZ * 668265263, 7);
		if (h != 0) return false;
		int lx = Math.floorMod(x, 256);
		int lz = Math.floorMod(z, 256);
		int cx = 100 + Math.floorMod(cellX * 17, 56);
		int cz = 100 + Math.floorMod(cellZ * 23, 56);
		int dx = lx - cx;
		int dz = lz - cz;
		return dx * dx + dz * dz < 90 * 90;
	}

	/** Basin center for ring carving. */
	public static int[] basinCenter(int x, int z) {
		int cellX = Math.floorDiv(x, 256);
		int cellZ = Math.floorDiv(z, 256);
		int cx = cellX * 256 + 100 + Math.floorMod(cellX * 17, 56);
		int cz = cellZ * 256 + 100 + Math.floorMod(cellZ * 23, 56);
		return new int[]{cx, cz};
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA) || !s.getFluidState().isEmpty();
	}
}
