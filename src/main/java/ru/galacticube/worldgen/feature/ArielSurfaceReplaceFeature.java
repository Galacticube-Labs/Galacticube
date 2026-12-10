package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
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
 * Ariel: bright icy crust, craters, chasma grabens. Full-column rewrite
 * so grass/stone/water never remain. LOCAL_MODIFICATIONS → ores see ariel_stone.
 * Surface ice only on solid stacks — no mid-air frost from stale heightmaps.
 */
public class ArielSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public ArielSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();
		BlockPos.Mutable m = new BlockPos.Mutable();

		BlockState stone = GCBlocks.ARIEL_STONE.getDefaultState();
		BlockState dust = GCBlocks.ARIEL_DUST.getDefaultState();
		BlockState ice = GCBlocks.ARIEL_ICE.getDefaultState();
		BlockState bright = GCBlocks.ARIEL_BRIGHT_ICE.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float fault = faultStrength(x, z);
				float crater = craterDepth(x, z);
				boolean brightPatch = isBrightTerrain(x, z, fault);

				int carveExtra = 0;
				if (crater > 0.15f) carveExtra = Math.max(carveExtra, Math.round(6 + 10 * crater));
				if (fault > 0.08f) carveExtra = Math.max(carveExtra, Math.round(8 + 22 * fault));
				int carveFloor = carveExtra > 0
						? Math.max(bottomY + 8, airY - 1 - carveExtra)
						: Integer.MIN_VALUE;

				int solidDepth = -1;
				for (int y = airY; y >= bottomY + 1; y--) {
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

					if (carveFloor != Integer.MIN_VALUE && y > carveFloor) {
						world.setBlockState(m, air, 2);
						solidDepth = -1;
						continue;
					}

					if (solidDepth < 0) solidDepth = 0;
					else solidDepth++;

					BlockState placed;
					if (solidDepth == 0) {
						if (brightPatch || fault > 0.2f) placed = bright;
						else if (crater > 0.25f) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 2) {
						placed = brightPatch ? bright : ice;
					} else if (solidDepth <= 8) {
						placed = ((y / 2) & 1) == 0 ? ice : stone;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Frost on real solid top after carve (never stale heightmap mid-air)
				if (fault > 0.35f && random.nextFloat() < 0.35f) {
					int top = findSolidTop(world, m, x, z, airY, bottomY);
					if (top > bottomY + 2) {
						m.set(x, top, z);
						world.setBlockState(m, bright, 2);
						m.set(x, top - 1, z);
						BlockState below = world.getBlockState(m);
						if (!below.isAir() && !below.isOf(Blocks.BEDROCK) && !isStructureKeep(below)) {
							world.setBlockState(m, ice, 2);
						}
					}
				}

				stripFloatingSurface(world, m, x, z, airY, bottomY, air);
			}
		}
		return true;
	}

	private static void stripFloatingSurface(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int y = fromY; y > bottomY + 1; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (!isArielSurface(s)) continue;
			m.set(x, y - 1, z);
			BlockState below = world.getBlockState(m);
			if (below.isAir() || isFluid(below)) {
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
			if (s.isAir() || isFluid(s) || s.isOf(Blocks.BEDROCK)) continue;
			return y;
		}
		return bottomY;
	}

	private static boolean isArielSurface(BlockState s) {
		return s.isOf(GCBlocks.ARIEL_DUST)
				|| s.isOf(GCBlocks.ARIEL_ICE)
				|| s.isOf(GCBlocks.ARIEL_BRIGHT_ICE);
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
				|| path.contains("bastion")
				|| path.contains("door")
				|| path.contains("pad")
				|| path.contains("machine")
				|| path.contains("tank")
				|| path.contains("cable")
				|| path.contains("pipe");
	}

	public static float faultStrength(int x, int z) {
		float a = bandStrength(Math.floorMod(x + z * 2, 180), 90, 7);
		float b = bandStrength(Math.floorMod(x * 3 - z, 260), 130, 6);
		float c = bandStrength(Math.floorMod(x - z * 2, 210), 105, 5);
		return Math.max(a, Math.max(b, c));
	}

	public static boolean isFault(int x, int z) {
		return faultStrength(x, z) > 0.18f;
	}

	public static boolean isNearFault(int x, int z, int radius) {
		if (faultStrength(x, z) > 0.12f) return true;
		int step = Math.max(2, radius / 4);
		for (int d = step; d <= radius; d += step) {
			if (faultStrength(x + d, z) > 0.12f) return true;
			if (faultStrength(x - d, z) > 0.12f) return true;
			if (faultStrength(x, z + d) > 0.12f) return true;
			if (faultStrength(x, z - d) > 0.12f) return true;
			if (faultStrength(x + d, z + d) > 0.12f) return true;
			if (faultStrength(x - d, z - d) > 0.12f) return true;
		}
		return false;
	}

	public static float craterDepth(int x, int z) {
		int cell = 48;
		int cx = Math.floorDiv(x, cell) * cell + cell / 2;
		int cz = Math.floorDiv(z, cell) * cell + cell / 2;
		int h = (int) MathHelper.hashCode(cx, 17, cz);
		if ((h & 3) == 0) return 0f;
		double dx = x - cx;
		double dz = z - cz;
		double r = 6.0 + (h & 7);
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= r) return 0f;
		float t = (float) (1.0 - d / r);
		return t * t;
	}

	public static boolean isBrightTerrain(int x, int z) {
		return isBrightTerrain(x, z, faultStrength(x, z));
	}

	private static boolean isBrightTerrain(int x, int z, float fault) {
		float n = ((int) MathHelper.hashCode(x / 12, 3, z / 12)) * (1.0f / Integer.MAX_VALUE);
		return n > 0.55f || fault > 0.25f;
	}

	private static float bandStrength(int pos, int center, int halfWidth) {
		int d = Math.abs(pos - center);
		if (d >= halfWidth) return 0f;
		return 1f - (d / (float) halfWidth);
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
