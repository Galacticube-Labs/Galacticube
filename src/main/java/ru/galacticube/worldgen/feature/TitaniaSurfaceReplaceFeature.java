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
 * Titania: light-gray ice plains, long Messina Chasmata canyons with terraced
 * walls, and Uriel crater as a landing landmark. Full-column rewrite so vanilla
 * grass/stone never remain. LOCAL_MODIFICATIONS → ores see titania_stone.
 */
public class TitaniaSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	/** Uriel crater centre — explorers can home in on spawn. */
	public static final int URIEL_X = 0;
	public static final int URIEL_Z = 40;
	public static final double URIEL_RIM_INNER = 36.0;
	public static final double URIEL_RIM_OUTER = 52.0;

	public TitaniaSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.TITANIA_STONE.getDefaultState();
		BlockState dust = GCBlocks.TITANIA_DUST.getDefaultState();
		BlockState ice = GCBlocks.TITANIA_ICE.getDefaultState();
		BlockState chasma = GCBlocks.TITANIA_CHASMA_ICE.getDefaultState();
		BlockState uriel = GCBlocks.TITANIA_URIEL_ICE.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (airY <= bottomY + 5) continue;

				float messina = messinaStrength(x, z);
				float urielAmt = urielStrength(x, z);
				float crater = craterDepth(x, z);
				boolean onUrielRim = urielAmt > 0.55f && urielAmt < 0.95f;
				boolean onUrielFloor = urielAmt >= 0.95f;
				boolean canyonFloor = messina > 0.72f;
				boolean canyonWall = messina > 0.12f && messina <= 0.72f;
				boolean crack = isIceCrack(x, z) && messina < 0.1f && urielAmt <= 0f;

				// Terraced Messina carve: deep centre, stepped shoulders
				int carveExtra = 0;
				if (onUrielFloor) carveExtra = Math.max(carveExtra, 16);
				else if (onUrielRim) carveExtra = Math.max(carveExtra, 5);
				else if (canyonFloor) carveExtra = Math.max(carveExtra, Math.round(28 + 18 * messina));
				else if (canyonWall) {
					// Three terrace bands by distance from canyon axis
					float t = messina;
					if (t > 0.5f) carveExtra = Math.max(carveExtra, Math.round(18 + 12 * t));
					else if (t > 0.3f) carveExtra = Math.max(carveExtra, Math.round(10 + 8 * t));
					else carveExtra = Math.max(carveExtra, Math.round(4 + 6 * t));
				} else if (crater > 0.15f) carveExtra = Math.max(carveExtra, Math.round(5 + 10 * crater));
				else if (crack) carveExtra = Math.max(carveExtra, 3);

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
						if (onUrielRim) placed = uriel;
						else if (onUrielFloor) placed = ice;
						else if (canyonFloor) placed = chasma;
						else if (canyonWall) placed = chasma;
						else if (crack) placed = chasma;
						else if (crater > 0.3f) placed = ice;
						else placed = dust;
					} else if (solidDepth <= 2) {
						if (onUrielRim) placed = uriel;
						else if (canyonWall || canyonFloor) placed = chasma;
						else placed = ice;
					} else if (solidDepth <= 8) {
						if (canyonWall || canyonFloor) {
							placed = ((y / 2) & 1) == 0 ? chasma : stone;
						} else {
							placed = ((y / 2) & 1) == 0 ? ice : stone;
						}
					} else {
						placed = stone;
					}
					world.setBlockState(m, placed, 2);
				}

				// Low hills on plains — bump a couple blocks of ice/dust
				if (messina < 0.08f && urielAmt <= 0f && crater < 0.1f && isPlainHill(x, z)
						&& random.nextFloat() < 0.55f) {
					int top = findSolidTop(world, m, x, z, airY, bottomY);
					if (top > bottomY + 2) {
						int h = 1 + (Math.floorMod(MathHelper.hashCode(x, 9, z), 2));
						for (int i = 1; i <= h; i++) {
							m.set(x, top + i, z);
							if (world.getBlockState(m).isAir()) {
								world.setBlockState(m, i == h ? dust : ice, 2);
							}
						}
					}
				}

				stripFloatingSurface(world, m, x, z, airY + 4, bottomY, air);
			}
		}
		return true;
	}

	/** 1 = Uriel floor centre, ~0.7 rim, 0 = outside. */
	public static float urielStrength(int x, int z) {
		double dx = x - URIEL_X;
		double dz = z - URIEL_Z;
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= URIEL_RIM_OUTER) return 0f;
		if (d <= URIEL_RIM_INNER) return 1f;
		float t = (float) ((URIEL_RIM_OUTER - d) / (URIEL_RIM_OUTER - URIEL_RIM_INNER));
		return 0.55f + 0.4f * t;
	}

	public static boolean isInUriel(int x, int z) {
		return urielStrength(x, z) > 0f;
	}

	public static boolean isOnUrielFloor(int x, int z) {
		return urielStrength(x, z) >= 0.95f;
	}

	/**
	 * Long Messina Chasmata corridors — wider / longer period than Ariel's faults
	 * so canyons read as continental-scale grabens.
	 */
	public static float messinaStrength(int x, int z) {
		float a = bandStrength(Math.floorMod(x + z * 2, 320), 160, 14);
		float b = bandStrength(Math.floorMod(x * 2 - z, 380), 190, 12);
		float c = bandStrength(Math.floorMod(x - z * 3, 290), 145, 11);
		float d = bandStrength(Math.floorMod(x * 3 + z, 420), 210, 10);
		return Math.max(Math.max(a, b), Math.max(c, d));
	}

	public static boolean isMessina(int x, int z) {
		return messinaStrength(x, z) > 0.18f;
	}

	public static boolean isNearMessina(int x, int z, int radius) {
		if (messinaStrength(x, z) > 0.12f) return true;
		int step = Math.max(2, radius / 4);
		for (int d = step; d <= radius; d += step) {
			if (messinaStrength(x + d, z) > 0.12f) return true;
			if (messinaStrength(x - d, z) > 0.12f) return true;
			if (messinaStrength(x, z + d) > 0.12f) return true;
			if (messinaStrength(x, z - d) > 0.12f) return true;
			if (messinaStrength(x + d, z + d) > 0.12f) return true;
			if (messinaStrength(x - d, z - d) > 0.12f) return true;
		}
		return false;
	}

	public static float craterDepth(int x, int z) {
		int cell = 40;
		int cx = Math.floorDiv(x, cell) * cell + cell / 2;
		int cz = Math.floorDiv(z, cell) * cell + cell / 2;
		if (urielStrength(cx, cz) > 0f) return 0f;
		if (messinaStrength(cx, cz) > 0.2f) return 0f;
		int h = (int) MathHelper.hashCode(cx, 53, cz);
		// Dense secondary cratering around Uriel
		double udx = cx - URIEL_X;
		double udz = cz - URIEL_Z;
		double ud = Math.sqrt(udx * udx + udz * udz);
		boolean nearUriel = ud > URIEL_RIM_OUTER && ud < URIEL_RIM_OUTER + 90;
		if (nearUriel) {
			if ((h & 1) == 0) return 0f;
		} else if ((h & 3) == 0) {
			return 0f;
		}
		double dx = x - cx;
		double dz = z - cz;
		double r = (nearUriel ? 3.5 : 5.0) + (h & 7);
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d >= r) return 0f;
		float t = (float) (1.0 - d / r);
		return t * t;
	}

	private static boolean isIceCrack(int x, int z) {
		float a = bandStrength(Math.floorMod(x * 5 - z * 2, 64), 32, 2);
		float b = bandStrength(Math.floorMod(x + z * 4, 72), 36, 2);
		return Math.max(a, b) > 0.35f;
	}

	private static boolean isPlainHill(int x, int z) {
		int h = (int) MathHelper.hashCode(x / 10, 7, z / 10);
		return (h & 7) == 0 && ((int) MathHelper.hashCode(x, 11, z) & 3) == 0;
	}

	private static float bandStrength(int pos, int center, int halfWidth) {
		int d = Math.abs(pos - center);
		if (d >= halfWidth) return 0f;
		return 1f - (d / (float) halfWidth);
	}

	private static void stripFloatingSurface(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY, BlockState air) {
		for (int y = fromY; y > bottomY + 1; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (!isTitaniaSurface(s)) continue;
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

	private static boolean isTitaniaSurface(BlockState s) {
		return s.isOf(GCBlocks.TITANIA_DUST)
				|| s.isOf(GCBlocks.TITANIA_ICE)
				|| s.isOf(GCBlocks.TITANIA_CHASMA_ICE)
				|| s.isOf(GCBlocks.TITANIA_URIEL_ICE);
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
