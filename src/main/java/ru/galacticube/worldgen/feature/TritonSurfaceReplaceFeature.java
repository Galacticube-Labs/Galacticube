package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Triton: nitrogen ice plains, frost, dark cracks, cantaloupe patches.
 * Full-column rewrite so vanilla grass/stone never remain and ice never floats.
 */
public class TritonSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public TritonSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.TRITON_STONE.getDefaultState();
		BlockState dust = GCBlocks.TRITON_DUST.getDefaultState();
		BlockState ice = GCBlocks.TRITON_ICE.getDefaultState();
		BlockState frost = GCBlocks.TRITON_FROST.getDefaultState();
		BlockState dark = GCBlocks.TRITON_DARK_DEPOSIT.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				boolean crack = isDarkCrack(x, z);
				boolean cantaloupe = isCantaloupe(x, z);
				boolean icePlain = isIcePlain(x, z);

				int solidDepth = -1;
				for (int y = airY + 8; y >= bottomY + 1; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);

					if (s.isOf(Blocks.BEDROCK)) {
						solidDepth = -1;
						continue;
					}
					if (isFluid(s)) {
						world.setBlockState(m, air, 2);
						solidDepth = -1;
						continue;
					}
					if (s.isAir()) {
						solidDepth = -1;
						continue;
					}
					if (isStructureKeep(s)) {
						solidDepth = -1;
						continue;
					}

					// Clear leftover plants / snow above real terrain then rewrite solids
					if (isFoliage(s)) {
						world.setBlockState(m, air, 2);
						solidDepth = -1;
						continue;
					}

					if (solidDepth < 0) solidDepth = 0;
					else solidDepth++;

					BlockState placed;
					if (crack && solidDepth <= 2) {
						placed = dark;
					} else if (solidDepth == 0) {
						if (icePlain) placed = frost;
						else if (cantaloupe) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 3) {
						if (icePlain || cantaloupe) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 8 && (icePlain || cantaloupe)) {
						placed = ice;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Cantaloupe mound: stack on solid top only (never float)
				if (cantaloupe && !crack && Math.floorMod(x * 17 + z * 31, 5) == 0) {
					int top = findSolidTop(world, m, x, z, airY + 8, bottomY);
					if (top > bottomY + 2) {
						m.set(x, top + 1, z);
						if (world.getBlockState(m).isAir()) {
							world.setBlockState(m, ice, 2);
						}
					}
				}

				stripFloatingSurface(world, m, x, z, airY + 10, bottomY, air);
			}
		}
		return true;
	}

	public static boolean isIcePlain(int x, int z) {
		int v = Math.floorMod(x * 13 + z * 29, 64);
		return v < 28 || v > 52;
	}

	public static boolean isDarkCrack(int x, int z) {
		int band = Math.floorMod(x + z / 3, 37);
		return band < 2 || band > 34;
	}

	public static boolean isCantaloupe(int x, int z) {
		int cellX = Math.floorDiv(x, 12);
		int cellZ = Math.floorDiv(z, 12);
		int h = (int) MathHelper.hashCode(cellX, 7, cellZ);
		if ((h & 7) > 2) return false;
		int lx = Math.floorMod(x, 12) - 6;
		int lz = Math.floorMod(z, 12) - 6;
		return lx * lx + lz * lz <= 16;
	}

	private static void stripFloatingSurface(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int y = fromY; y > bottomY + 1; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (!isTritonSurface(s)) continue;
			m.set(x, y - 1, z);
			BlockState below = world.getBlockState(m);
			if (below.isAir() || isFluid(below) || isFoliage(below)) {
				m.set(x, y, z);
				world.setBlockState(m, air, 2);
			}
		}
	}

	private static int findSolidTop(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY) {
		for (int y = fromY; y > bottomY; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (s.isAir() || isFluid(s) || isFoliage(s) || s.isOf(Blocks.BEDROCK)) continue;
			return y;
		}
		return bottomY;
	}

	private static boolean isTritonSurface(BlockState s) {
		return s.isOf(GCBlocks.TRITON_DUST)
				|| s.isOf(GCBlocks.TRITON_ICE)
				|| s.isOf(GCBlocks.TRITON_FROST)
				|| s.isOf(GCBlocks.TRITON_DARK_DEPOSIT)
				|| s.isOf(GCBlocks.TRITON_STONE);
	}

	private static boolean isFoliage(BlockState s) {
		return s.isOf(Blocks.GRASS) || s.isOf(Blocks.TALL_GRASS) || s.isOf(Blocks.FERN)
				|| s.isOf(Blocks.LARGE_FERN) || s.isOf(Blocks.DEAD_BUSH) || s.isOf(Blocks.SNOW)
				|| s.isOf(Blocks.SNOW_BLOCK) || s.isOf(Blocks.POWDER_SNOW)
				|| s.isOf(Blocks.DANDELION) || s.isOf(Blocks.POPPY)
				|| s.isOf(Blocks.SEAGRASS) || s.isOf(Blocks.TALL_SEAGRASS)
				|| s.isOf(Blocks.KELP) || s.isOf(Blocks.KELP_PLANT)
				|| s.isOf(Blocks.VINE) || s.isOf(Blocks.GLOW_LICHEN);
	}

	private static boolean isStructureKeep(BlockState s) {
		Identifier id = Registries.BLOCK.getId(s.getBlock());
		if (!"galacticube".equals(id.getNamespace())) return false;
		String path = id.getPath();
		return path.contains("rocket")
				|| path.contains("worker")
				|| path.contains("console")
				|| path.contains("crate")
				|| path.contains("panel")
				|| path.contains("glass")
				|| path.contains("metal")
				|| path.contains("crypt")
				|| path.contains("door")
				|| path.contains("pad")
				|| path.contains("machine")
				|| path.contains("tank")
				|| path.contains("cable")
				|| path.contains("pipe")
				|| path.contains("probe")
				|| path.contains("archive")
				|| path.contains("geyser");
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
