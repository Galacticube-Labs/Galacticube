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
 * Umbriel: near-black icy crust, dense old craters, and the landmark Wunda crater
 * (bright ring on dark floor) near world origin. Full-column rewrite so vanilla
 * grass/stone never remain. LOCAL_MODIFICATIONS → ores see umbriel_stone.
 */
public class UmbrielSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	/** Landmark crater centre — explorers can home in on spawn / (0,0). */
	public static final int WUNDA_X = 0;
	public static final int WUNDA_Z = 48;
	public static final double WUNDA_RADIUS = 42.0;
	public static final double WUNDA_RIM_INNER = 30.0;
	public static final double WUNDA_RIM_OUTER = 42.0;

	public UmbrielSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.UMBRIEL_STONE.getDefaultState();
		BlockState dust = GCBlocks.UMBRIEL_DUST.getDefaultState();
		BlockState darkIce = GCBlocks.UMBRIEL_DARK_ICE.getDefaultState();
		BlockState wundaIce = GCBlocks.UMBRIEL_WUNDA_ICE.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float crater = craterDepth(x, z);
				float wundaAmt = wundaStrength(x, z);
				boolean onWundaRim = wundaAmt > 0.55f && wundaAmt < 0.95f;
				boolean onWundaFloor = wundaAmt >= 0.95f;

				int carveExtra = 0;
				if (onWundaFloor) carveExtra = Math.max(carveExtra, 14);
				else if (onWundaRim) carveExtra = Math.max(carveExtra, 4);
				else if (crater > 0.15f) carveExtra = Math.max(carveExtra, Math.round(5 + 9 * crater));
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
						if (onWundaRim) placed = wundaIce;
						else if (onWundaFloor) placed = darkIce;
						else if (crater > 0.35f) placed = darkIce;
						else placed = dust;
					} else if (solidDepth <= 2) {
						placed = onWundaRim ? wundaIce : darkIce;
					} else if (solidDepth <= 8) {
						placed = ((y / 2) & 1) == 0 ? darkIce : stone;
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Sparse bright frost flecks (not Wunda) — rare ice lenses
				if (!onWundaRim && crater < 0.1f && random.nextFloat() < 0.015f) {
					int top = findSolidTop(world, m, x, z, airY, bottomY);
					if (top > bottomY + 2) {
						m.set(x, top, z);
						world.setBlockState(m, wundaIce, 2);
					}
				}

				stripFloatingSurface(world, m, x, z, airY, bottomY, air);
			}
		}
		return true;
	}

	/** 1 = crater floor centre, ~0.7 rim, 0 = outside. */
	public static float wundaStrength(int x, int z) {
		double dx = x - WUNDA_X;
		double dz = z - WUNDA_Z;
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= WUNDA_RIM_OUTER) return 0f;
		if (d <= WUNDA_RIM_INNER) return 1f;
		float t = (float) ((WUNDA_RIM_OUTER - d) / (WUNDA_RIM_OUTER - WUNDA_RIM_INNER));
		return 0.55f + 0.4f * t;
	}

	public static boolean isInWunda(int x, int z) {
		return wundaStrength(x, z) > 0f;
	}

	private static void stripFloatingSurface(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int y = fromY; y > bottomY + 1; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (!isUmbrielSurface(s)) continue;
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

	private static boolean isUmbrielSurface(BlockState s) {
		return s.isOf(GCBlocks.UMBRIEL_DUST)
				|| s.isOf(GCBlocks.UMBRIEL_DARK_ICE)
				|| s.isOf(GCBlocks.UMBRIEL_WUNDA_ICE);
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
				|| path.contains("probe");
	}

	public static float craterDepth(int x, int z) {
		int cell = 36;
		int cx = Math.floorDiv(x, cell) * cell + cell / 2;
		int cz = Math.floorDiv(z, cell) * cell + cell / 2;
		// Skip cells eaten by Wunda
		if (wundaStrength(cx, cz) > 0f) return 0f;
		int h = (int) MathHelper.hashCode(cx, 41, cz);
		if ((h & 1) == 0) return 0f; // denser cratering than Ariel
		double dx = x - cx;
		double dz = z - cz;
		double r = 4.0 + (h & 7);
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= r) return 0f;
		float t = (float) (1.0 - d / r);
		return t * t;
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
