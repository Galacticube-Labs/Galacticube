package ru.galacticube.worldgen.feature;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;

import org.jetbrains.annotations.Nullable;

/**
 * Shared surface-rewrite engine for the 2.1 worlds (Proxima b/c/d and the five Alpha Centauri planets).
 * <p>
 * Every column is rewritten from a height offset that is a pure function of world x/z
 * (value-noise undulation, hash-cell craters with raised rims, ridge bands, anomaly spires),
 * so chunk borders always line up. Blocks are only Mars-recolour planet blocks.
 */
public final class PlanetSurfaceEngine {
	private PlanetSurfaceEngine() {}

	/**
	 * @param patch          surface patch block (nullable)
	 * @param patchThreshold value-noise threshold in [0,1]; lower = more cover
	 * @param floor          block used on crater floors (nullable)
	 * @param spire          pillar cap block (nullable)
	 * @param spireChance    0..16 chance per 40-block cell
	 * @param craterChance   0..16 chance per 48-block cell
	 */
	public record Profile(BlockState stone, BlockState dust,
						  @Nullable BlockState patch, float patchThreshold,
						  @Nullable BlockState floor,
						  @Nullable BlockState spire, int spireChance,
						  int craterChance, int rMin, int rMax, int depthMax,
						  int undulate, int ridgeAmp, int seed) {}

	private static final int CELL = 48;
	private static final int MARGIN = 18;
	private static final int SPIRE_CELL = 40;

	public static boolean apply(StructureWorldAccess world, BlockPos origin, Profile p) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();
		int topLimit = world.getTopY() - 12;
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 6) continue;

				// 1. find the real solid surface (clearing plants / fluids above it)
				int surface = bottomY;
				for (int y = Math.min(airY + 8, topLimit); y > bottomY + 1; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir()) continue;
					if (!s.getFluidState().isEmpty() || s.getCollisionShape(world, m).isEmpty()) {
						world.setBlockState(m, air, 2);
						continue;
					}
					surface = y;
					break;
				}
				if (surface <= bottomY + 6) continue;

				// 2. height offset + features
				int spireH = spireHeight(x, z, p);
				int delta = terrainDelta(x, z, p);
				boolean bowl = delta <= -2;
				int newTop = surface + delta + spireH;
				newTop = Math.max(bottomY + 8, Math.min(topLimit, newTop));
				int solidTop = Math.max(surface, newTop);

				boolean patch = p.patch() != null && patchNoise(x, z, p) > p.patchThreshold();

				// 3. rewrite column top-down
				for (int y = solidTop; y > bottomY + 1; y--) {
					m.set(x, y, z);
					if (y > newTop) {
						if (y <= surface + 8) {
							BlockState cur = world.getBlockState(m);
							if (!cur.isAir()) world.setBlockState(m, air, 2);
						}
						continue;
					}
					BlockState cur = world.getBlockState(m);
					if (y <= surface) {
						if (cur.isOf(Blocks.BEDROCK)) continue;
						if (cur.isAir()) continue; // cave
						if (!cur.getFluidState().isEmpty()) {
							world.setBlockState(m, air, 2);
							continue;
						}
					}
					int depth = newTop - y;
					BlockState want;
					if (spireH > 0 && y > surface) {
						want = (y == newTop && p.spire() != null) ? p.spire() : p.stone();
					} else if (depth == 0) {
						if (bowl && p.floor() != null && delta <= -3) want = p.floor();
						else if (patch) want = p.patch();
						else want = p.dust();
					} else if (depth <= 2) {
						want = p.dust();
					} else {
						want = p.stone();
					}
					if (cur != want) world.setBlockState(m, want, 2);
				}
			}
		}
		return true;
	}

	// ---------------------------------------------------------------- height model

	static int terrainDelta(int x, int z, Profile p) {
		float d = 0f;
		if (p.undulate() > 0) {
			d += (smoothNoise(x * 0.028, z * 0.028, p.seed()) - 0.5f) * 2f * p.undulate();
			d += (smoothNoise(x * 0.09, z * 0.09, p.seed() + 5) - 0.5f) * 1.2f;
		}
		if (p.ridgeAmp() > 0) {
			float rn = smoothNoise(x * 0.018, z * 0.018, p.seed() + 11);
			float ridge = 1f - Math.abs(rn * 2f - 1f);
			if (ridge > 0.88f) d += p.ridgeAmp() * (ridge - 0.88f) / 0.12f;
		}
		d += craterDelta(x, z, p);
		return Math.round(d);
	}

	private static float craterDelta(int x, int z, Profile p) {
		if (p.craterChance() <= 0) return 0f;
		int cellX = Math.floorDiv(x, CELL);
		int cellZ = Math.floorDiv(z, CELL);
		int h = cellHash(cellX, cellZ, p.seed() + 101);
		if ((h & 15) >= p.craterChance()) return 0f;
		int span = CELL - MARGIN * 2;
		int cx = cellX * CELL + MARGIN + ((h >>> 4) & 0xFF) % span;
		int cz = cellZ * CELL + MARGIN + ((h >>> 12) & 0xFF) % span;
		float r = p.rMin() + ((h >>> 20) & 0xFF) % Math.max(1, p.rMax() - p.rMin() + 1);
		double dist = Math.sqrt((double) (x - cx) * (x - cx) + (double) (z - cz) * (z - cz));
		float t = (float) (dist / r);
		if (t >= 1.3f) return 0f;
		float depth = p.depthMax() * (0.55f + 0.45f * ((h >>> 28) & 7) / 7f);
		if (t < 1f) {
			float bowl = 1f - t * t;
			return -depth * bowl + rimLift(t);
		}
		return rimLift(t);
	}

	private static float rimLift(float t) {
		float k = 1f - Math.abs(t - 1.05f) / 0.3f;
		return k > 0f ? 2.2f * k : 0f;
	}

	private static int spireHeight(int x, int z, Profile p) {
		if (p.spireChance() <= 0 || p.spire() == null) return 0;
		int cellX = Math.floorDiv(x, SPIRE_CELL);
		int cellZ = Math.floorDiv(z, SPIRE_CELL);
		int h = cellHash(cellX, cellZ, p.seed() + 211);
		if ((h & 15) >= p.spireChance()) return 0;
		int cx = cellX * SPIRE_CELL + 6 + ((h >>> 4) & 0xFF) % (SPIRE_CELL - 12);
		int cz = cellZ * SPIRE_CELL + 6 + ((h >>> 12) & 0xFF) % (SPIRE_CELL - 12);
		int ax = Math.abs(x - cx);
		int az = Math.abs(z - cz);
		int height = 5 + ((h >>> 20) & 7);
		if (ax + az == 0) return height;
		if (ax + az == 1) return height - 3;
		if (ax == 1 && az == 1) return Math.max(1, height - 5);
		return 0;
	}

	private static float patchNoise(int x, int z, Profile p) {
		float n = smoothNoise(x * 0.045, z * 0.045, p.seed() + 3);
		float detail = smoothNoise(x * 0.2, z * 0.2, p.seed() + 9);
		return n * 0.8f + detail * 0.2f;
	}

	// ---------------------------------------------------------------- noise

	private static int cellHash(int cx, int cz, int seed) {
		int h = cx * 374761393 + cz * 668265263 + seed * 1442695041;
		h = (h ^ (h >>> 13)) * 1274126177;
		h ^= h >>> 16;
		return h & 0x7FFFFFFF;
	}

	private static float lattice(int x, int z, int seed) {
		return (cellHash(x, z, seed) & 0xFFFFFF) / 16777216f;
	}

	private static float smoothNoise(double x, double z, int seed) {
		int x0 = (int) Math.floor(x);
		int z0 = (int) Math.floor(z);
		float fx = (float) (x - x0);
		float fz = (float) (z - z0);
		float sx = fx * fx * (3f - 2f * fx);
		float sz = fz * fz * (3f - 2f * fz);
		float a = lattice(x0, z0, seed);
		float b = lattice(x0 + 1, z0, seed);
		float c = lattice(x0, z0 + 1, seed);
		float d = lattice(x0 + 1, z0 + 1, seed);
		float top = a + (b - a) * sx;
		float bot = c + (d - c) * sx;
		return top + (bot - top) * sz;
	}
}

