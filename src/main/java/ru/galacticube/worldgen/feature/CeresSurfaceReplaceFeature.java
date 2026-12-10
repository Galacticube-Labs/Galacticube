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
 * Ceres: dusty ice world with Occator-style salt crater floors and ice plains.
 * Full-column rewrite — no floating ice / vanilla leftovers.
 */
public class CeresSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public CeresSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.CERES_STONE.getDefaultState();
		BlockState dust = GCBlocks.CERES_DUST.getDefaultState();
		BlockState ice = GCBlocks.CERES_ICE.getDefaultState();
		BlockState salt = GCBlocks.CERES_SALT.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float occator = occatorStrength(x, z);
				boolean saltFloor = occator >= 0.88f;
				boolean saltRim = occator > 0.50f && occator < 0.88f;
				boolean saltSlope = occator > 0.10f && occator <= 0.50f;
				boolean icePlain = !saltFloor && !saltRim && isIcePlain(x, z);

				int carveExtra = 0;
				if (saltFloor) carveExtra = 4 + Math.round(8 * (occator - 0.88f) / 0.12f);
				else if (saltSlope) carveExtra = 1 + Math.round(4 * occator);
				else if (saltRim) carveExtra = 0;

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
						if (saltFloor) placed = salt;
						else if (saltRim) placed = salt;
						else if (icePlain) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 2) {
						if (saltFloor || saltRim) placed = salt;
						else if (icePlain) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 6 && (icePlain || saltFloor)) {
						placed = icePlain ? ice : stone;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Occator rim mound — salt-capped stone
				if (saltRim) {
					int top = findSolidTop(world, m, x, z, airY + 8, bottomY);
					if (top > bottomY + 2) {
						float rimT = (occator - 0.50f) / 0.38f;
						int h = 1 + Math.round((1f - Math.abs(rimT - 0.5f) * 2f) * 2f);
						for (int i = 1; i <= h; i++) {
							m.set(x, top + i, z);
							if (!world.getBlockState(m).isAir() && !isFoliage(world.getBlockState(m))) break;
							world.setBlockState(m, i == h ? salt : stone, 2);
						}
					}
				}

				stripFloating(world, m, x, z, airY + 14, bottomY, air);
			}
		}
		return true;
	}

	/**
	 * Rare large Occator-like basin. 0 = outside, ≥0.88 bright salt floor.
	 */
	public static float occatorStrength(int x, int z) {
		int cell = 96;
		int cellX = Math.floorDiv(x, cell);
		int cellZ = Math.floorDiv(z, cell);
		int h = (int) MathHelper.hashCode(cellX, 19, cellZ);
		// ~12% of cells host a salt crater
		if ((h & 15) > 1) return 0f;

		int cx = cellX * cell + cell / 2 + ((h >> 4) & 15) - 7;
		int cz = cellZ * cell + cell / 2 + ((h >> 8) & 15) - 7;
		double dx = x - cx;
		double dz = z - cz;
		double d = Math.sqrt(dx * dx + dz * dz);
		double r = 18.0 + (h & 7) * 1.2; // ~18–26
		if (d >= r) return 0f;

		float t = (float) (1.0 - d / r);
		if (t >= 0.50f) return 0.88f + 0.12f * ((t - 0.50f) / 0.50f);
		if (t >= 0.22f) return 0.50f + 0.38f * ((t - 0.22f) / 0.28f);
		return 0.10f + 0.40f * (t / 0.22f);
	}

	public static boolean isIcePlain(int x, int z) {
		int v = Math.floorMod(x * 11 + z * 23, 48);
		return v < 14 || v > 40;
	}

	private static void stripFloating(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int pass = 0; pass < 3; pass++) {
			for (int y = fromY; y > bottomY + 1; y--) {
				m.set(x, y, z);
				BlockState s = world.getBlockState(m);
				if (!isCeresSurface(s)) continue;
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

	private static boolean isCeresSurface(BlockState s) {
		return s.isOf(GCBlocks.CERES_DUST) || s.isOf(GCBlocks.CERES_STONE)
				|| s.isOf(GCBlocks.CERES_ICE) || s.isOf(GCBlocks.CERES_SALT);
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
				|| path.contains("machine") || path.contains("tank") || path.contains("cable")
				|| path.contains("pipe") || path.contains("probe") || path.contains("archive")
				|| path.contains("brick") || path.contains("salt_ore");
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
