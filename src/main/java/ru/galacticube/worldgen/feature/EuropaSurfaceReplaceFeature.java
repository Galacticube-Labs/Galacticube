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
 * Europa: bright ice shell, dark lineae, chaos terrain, sub-ice ocean pockets.
 */
public class EuropaSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public EuropaSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState ice = GCBlocks.EUROPA_ICE.getDefaultState();
		BlockState packed = GCBlocks.EUROPA_PACKED_ICE.getDefaultState();
		BlockState frost = GCBlocks.EUROPA_FROST.getDefaultState();
		BlockState lineae = GCBlocks.EUROPA_LINEAE.getDefaultState();
		BlockState chaos = GCBlocks.EUROPA_CHAOS.getDefaultState();
		BlockState stone = GCBlocks.EUROPA_STONE.getDefaultState();
		BlockState dust = GCBlocks.EUROPA_DUST.getDefaultState();
		BlockState organic = GCBlocks.ORGANIC_ICE.getDefaultState();

		boolean chaosPatch = isChaosTerrain(startX + 8, startZ + 8);

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				boolean onLinea = isLinea(x, z);
				boolean localChaos = chaosPatch || isChaosTerrain(x, z);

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
					if (onLinea && depth <= 2) {
						world.setBlockState(m, lineae, 2);
					} else if (localChaos && depth <= 5) {
						world.setBlockState(m, depth == 0 ? chaos : (random.nextFloat() < 0.35f ? chaos : ice), 2);
					} else if (depth == 0) {
						world.setBlockState(m, frost, 2);
					} else if (depth <= 5) {
						world.setBlockState(m, ice, 2);
					} else if (depth <= 14) {
						world.setBlockState(m, packed, 2);
					} else if (depth <= 18) {
						world.setBlockState(m, dust, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				// Salt / organic staining along lineae (inside solid crust only)
				if (onLinea && random.nextFloat() < 0.10f) {
					int embedY = surfaceY - 1 - random.nextInt(2);
					m.set(x, embedY, z);
					BlockState cur = world.getBlockState(m);
					if (!cur.isAir() && !cur.isOf(Blocks.BEDROCK)) {
						world.setBlockState(m, organic, 2);
					}
				}

				// Chaos: shallow pits that always leave a solid chaos floor (no floating rims)
				if (localChaos && random.nextFloat() < 0.10f) {
					int pit = 1 + random.nextInt(2);
					for (int d = 0; d < pit; d++) {
						m.set(x, surfaceY - d, z);
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
					m.set(x, surfaceY - pit, z);
					if (!world.getBlockState(m).isOf(Blocks.BEDROCK)) {
						world.setBlockState(m, chaos, 2);
					}
				}

				// Sub-ice ocean pocket
				if (random.nextInt(40) == 0) {
					carveSubIceOcean(world, m, x, z, surfaceY, bottomY, random, stone);
				}
			}
		}

		// Drop any frost/ice that ended up floating in air (ridge/chaos leftovers)
		removeFloatingIce(world, startX, startZ, bottomY);
		return true;
	}

	/** Public for ridge feature post-pass in the same chunk. Bottom-up so stacked floaters cascade. */
	static void removeFloatingIce(StructureWorldAccess world, int startX, int startZ, int bottomY) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int minY = bottomY + 4;
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				for (int y = minY; y <= top; y++) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (!isLooseIce(s)) continue;
					// Air only — keep ice roofs over sub-ice ocean pockets
					if (world.getBlockState(m.down()).isAir()) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}
			}
		}
	}

	private static boolean isLooseIce(BlockState s) {
		return s.isOf(GCBlocks.EUROPA_FROST)
				|| s.isOf(GCBlocks.EUROPA_ICE)
				|| s.isOf(GCBlocks.EUROPA_PACKED_ICE)
				|| s.isOf(GCBlocks.EUROPA_CHAOS)
				|| s.isOf(GCBlocks.ORGANIC_ICE);
	}

	/**
	 * Crossing dark bands (Europa lineae) — two intersecting stripe families.
	 */
	public static boolean isLinea(int x, int z) {
		int bandA = Math.floorMod(z + x / 5, 56);
		int bandB = Math.floorMod(x - z / 4, 72);
		boolean a = bandA < 2 || bandA > 54;
		boolean b = bandB < 2 || bandB > 70;
		return a || b;
	}

	/** Sparse chaos-terrain cells (~1/12 of surface). */
	public static boolean isChaosTerrain(int x, int z) {
		int cellX = Math.floorDiv(x, 96);
		int cellZ = Math.floorDiv(z, 96);
		int h = Math.floorMod(cellX * 374761393 + cellZ * 668265263, 12);
		if (h != 0) return false;
		int lx = Math.floorMod(x, 96);
		int lz = Math.floorMod(z, 96);
		return lx > 12 && lx < 84 && lz > 12 && lz < 84;
	}

	private static void carveSubIceOcean(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int surfaceY, int bottomY, Random random, BlockState stoneFloor) {
		int cy = MathHelper.clamp(surfaceY - 20 - random.nextInt(28), bottomY + 10, surfaceY - 14);
		int r = 4 + random.nextInt(4);
		for (int dx = -r; dx <= r; dx++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dz = -r; dz <= r; dz++) {
					double d = (dx * dx) / (double) (r * r) + (dy * dy) / (double) (r * r)
							+ (dz * dz) / (double) (r * r);
					if (d > 1.05) continue;
					m.set(x + dx, cy + dy, z + dz);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK) || s.isAir()) continue;
					if (dy < -r + 2) {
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
