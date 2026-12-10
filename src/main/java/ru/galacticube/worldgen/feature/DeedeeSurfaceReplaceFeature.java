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
 * DeeDee (~92 AU): dark crust with bowl craters, ice patches, and ridge formations.
 * Strips vanilla grass/water leftovers from overworld noise.
 */
public class DeedeeSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public DeedeeSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.DEEDEE_STONE.getDefaultState();
		BlockState dust = GCBlocks.DEEDEE_DUST.getDefaultState();
		BlockState ice = GCBlocks.DEEDEE_ICE.getDefaultState();
		BlockState craterIce = GCBlocks.DEEDEE_CRATER_ICE.getDefaultState();
		BlockState ridge = GCBlocks.DEEDEE_RIDGE.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float crater = craterStrength(x, z);
				boolean onFloor = crater >= 0.90f;
				boolean onRim = crater > 0.52f && crater < 0.90f;
				boolean onSlope = crater > 0.10f && crater <= 0.52f;
				boolean iceField = crater < 0.10f && isIceField(x, z);
				boolean ridgeBand = crater < 0.10f && !iceField && isRidge(x, z);

				int carveExtra = 0;
				if (onFloor) carveExtra = 4 + Math.round(7 * (crater - 0.90f) / 0.10f);
				else if (onSlope) carveExtra = 2 + Math.round(3 * crater);
				else if (onRim) carveExtra = 0;

				int carveFloor = carveExtra > 0
						? Math.max(bottomY + 8, airY - 1 - carveExtra)
						: Integer.MIN_VALUE;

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
					if (isFoliage(s)) {
						world.setBlockState(m, air, 2);
						solidDepth = -1;
						continue;
					}

					if (carveFloor != Integer.MIN_VALUE && y > carveFloor) {
						world.setBlockState(m, air, 2);
						solidDepth = -1;
						continue;
					}

					if (solidDepth < 0) solidDepth = 0;
					else solidDepth++;

					BlockState placed;
					if (solidDepth == 0) {
						if (onFloor) placed = craterIce;
						else if (iceField) placed = ice;
						else if (ridgeBand) placed = ridge;
						else placed = dust;
					} else if (solidDepth <= 2) {
						if (onFloor) placed = craterIce;
						else if (iceField) placed = ice;
						else if (ridgeBand) placed = ridge;
						else placed = dust;
					} else if (solidDepth <= 5 && (iceField || onFloor)) {
						placed = ice;
					} else if (ridgeBand && solidDepth <= 4) {
						placed = ridge;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				if (onRim) {
					int top = findSolidTop(world, m, x, z, airY + 8, bottomY);
					if (top > bottomY + 2) {
						float rimT = (crater - 0.52f) / 0.38f;
						int h = 1 + Math.round((1f - Math.abs(rimT - 0.5f) * 2f) * 2f);
						for (int i = 1; i <= h; i++) {
							m.set(x, top + i, z);
							if (!world.getBlockState(m).isAir() && !isFoliage(world.getBlockState(m))) break;
							world.setBlockState(m, i == h ? dust : ridge, 2);
						}
					}
				}

				// Sparse ridge spines
				if (ridgeBand && Math.floorMod(x * 19 + z * 41, 7) == 0) {
					int top = findSolidTop(world, m, x, z, airY + 8, bottomY);
					if (top > bottomY + 2) {
						int h = 1 + Math.floorMod(x + z, 3);
						for (int i = 1; i <= h; i++) {
							m.set(x, top + i, z);
							if (!world.getBlockState(m).isAir()) break;
							world.setBlockState(m, ridge, 2);
						}
					}
				}

				stripFloating(world, m, x, z, airY + 14, bottomY, air);
			}
		}
		return true;
	}

	public static float craterStrength(int x, int z) {
		int cell = 36;
		int cellX = Math.floorDiv(x, cell);
		int cellZ = Math.floorDiv(z, cell);
		int h = (int) MathHelper.hashCode(cellX, 23, cellZ);
		if ((h & 7) > 3) return 0f; // ~50% of cells

		int cx = cellX * cell + cell / 2 + ((h >> 3) & 7) - 3;
		int cz = cellZ * cell + cell / 2 + ((h >> 6) & 7) - 3;
		double dx = x - cx;
		double dz = z - cz;
		double d = Math.sqrt(dx * dx + dz * dz);
		double r = 8.0 + (h & 15) * 0.5;
		if (d >= r) return 0f;

		float t = (float) (1.0 - d / r);
		if (t >= 0.52f) return 0.90f + 0.10f * ((t - 0.52f) / 0.48f);
		if (t >= 0.22f) return 0.52f + 0.38f * ((t - 0.22f) / 0.30f);
		return 0.10f + 0.42f * (t / 0.22f);
	}

	public static boolean isIceField(int x, int z) {
		int v = Math.floorMod(x * 17 + z * 31, 55);
		return v < 12;
	}

	public static boolean isRidge(int x, int z) {
		int band = Math.floorMod(x * 2 + z / 2, 29);
		return band < 3 || band > 26;
	}

	private static void stripFloating(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int pass = 0; pass < 3; pass++) {
			for (int y = fromY; y > bottomY + 1; y--) {
				m.set(x, y, z);
				BlockState s = world.getBlockState(m);
				if (!isDeedeeSurface(s)) continue;
				m.set(x, y - 1, z);
				BlockState below = world.getBlockState(m);
				if (below.isAir() || isFluid(below) || isFoliage(below)) {
					m.set(x, y, z);
					world.setBlockState(m, air, 2);
				}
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

	private static boolean isDeedeeSurface(BlockState s) {
		return s.isOf(GCBlocks.DEEDEE_DUST) || s.isOf(GCBlocks.DEEDEE_STONE)
				|| s.isOf(GCBlocks.DEEDEE_ICE) || s.isOf(GCBlocks.DEEDEE_RIDGE)
				|| s.isOf(GCBlocks.DEEDEE_CRATER_ICE);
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
		return path.contains("rocket") || path.contains("worker") || path.contains("console")
				|| path.contains("crate") || path.contains("panel") || path.contains("glass")
				|| path.contains("metal") || path.contains("door") || path.contains("pad")
				|| path.contains("machine") || path.contains("tank") || path.contains("abyss")
				|| path.contains("probe") || path.contains("archive");
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
