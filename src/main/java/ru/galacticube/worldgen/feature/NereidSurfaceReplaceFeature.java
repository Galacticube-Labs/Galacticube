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
 * Nereid: dark rocky crust with proper bowl craters (carve depth), not stacked
 * pillars on dust and not thin ring/stripe walls.
 */
public class NereidSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public NereidSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.NEREID_STONE.getDefaultState();
		BlockState dust = GCBlocks.NEREID_DUST.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float crater = craterStrength(x, z);
				boolean onFloor = crater >= 0.92f;
				boolean onRim = crater > 0.55f && crater < 0.92f;
				boolean onSlope = crater > 0.12f && crater <= 0.55f;

				// Bowl from carving only — deeper in centre, shallow on slope, none on rim
				int carveExtra = 0;
				if (onFloor) carveExtra = 5 + Math.round(6 * (crater - 0.92f) / 0.08f);
				else if (onSlope) carveExtra = 2 + Math.round(4 * crater);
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
						// Floor exposes more stone; rim/plains keep dust cap
						placed = onFloor ? stone : dust;
					} else if (solidDepth <= 2) {
						placed = onFloor || onSlope ? stone : dust;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Thick rim = continuous stone mound topped with dust (never loose blocks on dust)
				if (onRim) {
					int top = findSolidTop(world, m, x, z, airY + 8, bottomY);
					if (top > bottomY + 2) {
						// Rim height fades with distance from rim band centre
						float rimT = (crater - 0.55f) / 0.37f; // 0 at outer, 1 at inner rim
						int h = 1 + Math.round((1f - Math.abs(rimT - 0.5f) * 2f) * 2f); // 1..3
						for (int i = 1; i <= h; i++) {
							m.set(x, top + i, z);
							if (!world.getBlockState(m).isAir() && !isFoliage(world.getBlockState(m))) break;
							world.setBlockState(m, i == h ? dust : stone, 2);
						}
					}
				}

				stripFloatingSurface(world, m, x, z, airY + 14, bottomY, air);
			}
		}
		return true;
	}

	/**
	 * 0 = outside, ~0.55–0.92 rim band, ≥0.92 floor centre.
	 * Smooth radial bowl — not a 1–2 block thin ring stripe.
	 */
	public static float craterStrength(int x, int z) {
		int cell = 40;
		int cellX = Math.floorDiv(x, cell);
		int cellZ = Math.floorDiv(z, cell);
		int h = (int) MathHelper.hashCode(cellX, 11, cellZ);
		// ~40% of cells get a crater
		if ((h & 7) > 2) return 0f;

		int cx = cellX * cell + cell / 2 + ((h >> 3) & 7) - 3;
		int cz = cellZ * cell + cell / 2 + ((h >> 6) & 7) - 3;
		double dx = x - cx;
		double dz = z - cz;
		double d = Math.sqrt(dx * dx + dz * dz);
		double r = 9.0 + (h & 15) * 0.45; // ~9–16
		if (d >= r) return 0f;

		float t = (float) (1.0 - d / r); // 1 centre → 0 edge
		// Floor is inner ~45%; rim is next ~30%; outer slope the rest
		if (t >= 0.55f) return 0.92f + 0.08f * ((t - 0.55f) / 0.45f);
		if (t >= 0.25f) return 0.55f + 0.37f * ((t - 0.25f) / 0.30f);
		return 0.12f + 0.43f * (t / 0.25f);
	}

	/** @deprecated kept for any callers; prefer {@link #craterStrength} */
	@Deprecated
	public static int craterDepth(int x, int z) {
		float s = craterStrength(x, z);
		if (s < 0.12f) return 0;
		return Math.max(1, Math.round(s * 8f));
	}

	public static boolean isCraterRim(int x, int z) {
		float s = craterStrength(x, z);
		return s > 0.55f && s < 0.92f;
	}

	private static void stripFloatingSurface(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		// Multi-pass: remove anything with air/fluid under it (stone-on-dust towers too if mid-air)
		for (int pass = 0; pass < 3; pass++) {
			for (int y = fromY; y > bottomY + 1; y--) {
				m.set(x, y, z);
				BlockState s = world.getBlockState(m);
				if (!isNereidSurface(s)) continue;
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

	private static boolean isNereidSurface(BlockState s) {
		return s.isOf(GCBlocks.NEREID_DUST) || s.isOf(GCBlocks.NEREID_STONE);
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
				|| path.contains("door")
				|| path.contains("pad")
				|| path.contains("machine")
				|| path.contains("tank")
				|| path.contains("cable")
				|| path.contains("pipe")
				|| path.contains("probe")
				|| path.contains("archive");
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
