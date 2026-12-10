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
 * Oberon: ancient cold cratered crust, darker than Titania. Landmarks Hamlet
 * (dark floor) and Othello (dark deposits), deep secondary craters, raised rims
 * / ice cliffs. Full-column rewrite. LOCAL_MODIFICATIONS → ores see oberon_stone.
 */
public class OberonSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public static final int HAMLET_X = 0;
	public static final int HAMLET_Z = 36;
	public static final double HAMLET_RIM_INNER = 34.0;
	public static final double HAMLET_RIM_OUTER = 48.0;

	public static final int OTHELLO_X = 72;
	public static final int OTHELLO_Z = -28;
	public static final double OTHELLO_RIM_INNER = 26.0;
	public static final double OTHELLO_RIM_OUTER = 38.0;

	public OberonSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.OBERON_STONE.getDefaultState();
		BlockState dust = GCBlocks.OBERON_DUST.getDefaultState();
		BlockState ice = GCBlocks.OBERON_ICE.getDefaultState();
		BlockState dark = GCBlocks.OBERON_DARK_DEPOSIT.getDefaultState();
		BlockState rim = GCBlocks.OBERON_RIM_ICE.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float hamlet = landmarkStrength(x, z, HAMLET_X, HAMLET_Z, HAMLET_RIM_INNER, HAMLET_RIM_OUTER);
				float othello = landmarkStrength(x, z, OTHELLO_X, OTHELLO_Z, OTHELLO_RIM_INNER, OTHELLO_RIM_OUTER);
				float crater = craterDepth(x, z);
				boolean darkPatch = isDarkPatch(x, z);
				boolean onHamletRim = hamlet > 0.55f && hamlet < 0.95f;
				boolean onHamletFloor = hamlet >= 0.95f;
				boolean onOthelloRim = othello > 0.55f && othello < 0.95f;
				boolean onOthelloFloor = othello >= 0.95f;
				boolean onRim = onHamletRim || onOthelloRim || (crater > 0.55f && crater < 0.85f);
				boolean onDeepFloor = onHamletFloor || onOthelloFloor || crater > 0.85f;

				int carveExtra = 0;
				if (onHamletFloor) carveExtra = Math.max(carveExtra, 18);
				else if (onOthelloFloor) carveExtra = Math.max(carveExtra, 14);
				else if (onHamletRim || onOthelloRim) carveExtra = Math.max(carveExtra, 3);
				else if (crater > 0.12f) carveExtra = Math.max(carveExtra, Math.round(8 + 16 * crater));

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
						if (onHamletRim || onOthelloRim) placed = rim;
						else if (onHamletFloor || onOthelloFloor) placed = dark;
						else if (onDeepFloor) placed = dark;
						else if (onRim) placed = rim;
						else if (darkPatch) placed = dark;
						else if (crater > 0.35f) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 2) {
						if (onHamletRim || onOthelloRim || onRim) placed = rim;
						else if (onDeepFloor || darkPatch) placed = dark;
						else placed = ice;
					} else if (solidDepth <= 8) {
						placed = ((y / 2) & 1) == 0 ? ice : stone;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Raised crater rims / ice cliffs (mountainous walls)
				if ((onHamletRim || onOthelloRim || (crater > 0.5f && crater < 0.82f))
						&& random.nextFloat() < 0.7f) {
					int top = findSolidTop(world, m, x, z, airY + 6, bottomY);
					if (top > bottomY + 2) {
						int h = 2 + Math.floorMod(MathHelper.hashCode(x, 19, z), 4);
						if (onHamletRim) h += 2;
						for (int i = 1; i <= h; i++) {
							m.set(x, top + i, z);
							if (world.getBlockState(m).isAir()) {
								world.setBlockState(m, i == h ? rim : ice, 2);
							}
						}
					}
				}

				stripFloatingSurface(world, m, x, z, airY + 8, bottomY, air);
			}
		}
		return true;
	}

	/** 1 = floor centre, ~0.7 rim, 0 = outside. */
	public static float landmarkStrength(int x, int z, int cx, int cz, double rimInner, double rimOuter) {
		double dx = x - cx;
		double dz = z - cz;
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= rimOuter) return 0f;
		if (d <= rimInner) return 1f;
		float t = (float) ((rimOuter - d) / (rimOuter - rimInner));
		return 0.55f + 0.4f * t;
	}

	public static float hamletStrength(int x, int z) {
		return landmarkStrength(x, z, HAMLET_X, HAMLET_Z, HAMLET_RIM_INNER, HAMLET_RIM_OUTER);
	}

	public static float othelloStrength(int x, int z) {
		return landmarkStrength(x, z, OTHELLO_X, OTHELLO_Z, OTHELLO_RIM_INNER, OTHELLO_RIM_OUTER);
	}

	public static boolean isOnHamletFloor(int x, int z) {
		return hamletStrength(x, z) >= 0.95f;
	}

	public static boolean isOnOthelloFloor(int x, int z) {
		return othelloStrength(x, z) >= 0.95f;
	}

	public static boolean isNearHamlet(int x, int z, int radius) {
		return hamletStrength(x, z) > 0f || distSq(x, z, HAMLET_X, HAMLET_Z) <= radius * radius;
	}

	public static boolean isNearOthello(int x, int z, int radius) {
		return othelloStrength(x, z) > 0f || distSq(x, z, OTHELLO_X, OTHELLO_Z) <= radius * radius;
	}

	private static int distSq(int x, int z, int cx, int cz) {
		int dx = x - cx;
		int dz = z - cz;
		return dx * dx + dz * dz;
	}

	/** Dense ancient cratering — Oberon's defining terrain. */
	public static float craterDepth(int x, int z) {
		int cell = 28;
		int cx = Math.floorDiv(x, cell) * cell + cell / 2;
		int cz = Math.floorDiv(z, cell) * cell + cell / 2;
		if (hamletStrength(cx, cz) > 0f || othelloStrength(cx, cz) > 0f) return 0f;
		int h = (int) MathHelper.hashCode(cx, 61, cz);
		// denser than Umbriel/Titania
		if ((h & 1) != 0 && (h & 2) != 0) return 0f;
		double dx = x - cx;
		double dz = z - cz;
		double r = 5.0 + (h & 15) * 0.55;
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= r) return 0f;
		float t = (float) (1.0 - d / r);
		return t * t;
	}

	/** Dark albedo patches — distinguishes Oberon from brighter Titania. */
	public static boolean isDarkPatch(int x, int z) {
		if (hamletStrength(x, z) > 0f || othelloStrength(x, z) > 0f) return false;
		float n = ((int) MathHelper.hashCode(x / 14, 23, z / 14)) * (1.0f / Integer.MAX_VALUE);
		float m = ((int) MathHelper.hashCode(x / 8, 29, z / 8)) * (1.0f / Integer.MAX_VALUE);
		return n > 0.62f || (n > 0.45f && m > 0.7f);
	}

	private static void stripFloatingSurface(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int y = fromY; y > bottomY + 1; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (!isOberonSurface(s)) continue;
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

	private static boolean isOberonSurface(BlockState s) {
		return s.isOf(GCBlocks.OBERON_DUST)
				|| s.isOf(GCBlocks.OBERON_ICE)
				|| s.isOf(GCBlocks.OBERON_DARK_DEPOSIT)
				|| s.isOf(GCBlocks.OBERON_RIM_ICE);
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
