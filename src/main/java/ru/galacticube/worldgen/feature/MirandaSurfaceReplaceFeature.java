package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Miranda surface: replace amplified mountain terrain with miranda stone/ice,
 * carve Veneneia / Inverness chevron canyons, place wall crystals + dense Ti floors.
 * Height variation comes from {@code minecraft:amplified} — no custom scarps.
 * <p>
 * Full-column replace (like Europa): amplified oceans/caves otherwise leave
 * vanilla grass, stone and water below a shallow pass.
 */
public class MirandaSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public MirandaSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState stone = GCBlocks.MIRANDA_STONE.getDefaultState();
		BlockState dust = GCBlocks.MIRANDA_DUST.getDefaultState();
		BlockState ice = GCBlocks.MIRANDA_ICE.getDefaultState();
		BlockState crystal = GCBlocks.CHEVRON_CRYSTAL_ORE.getDefaultState();
		BlockState denseTi = GCBlocks.MIRANDA_DENSE_TITANIUM_ORE.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 8) continue;

				float canyonT = canyonStrength(x, z);

				// 1) Strip all fluids in the column (amplified aquifers / oceans)
				for (int y = surfaceY; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}

				// 2) Top solid after fluid wipe — dust/ice layering uses this, not water height
				int solidTop = findSolidTop(world, m, x, z, surfaceY, bottomY);
				if (solidTop <= bottomY) continue;

				// 3) Full-column vanilla → Miranda (grass/dirt/stone/deepslate/…)
				for (int y = solidTop; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					if (s.isAir()) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;
					if (!isVanillaTerrain(s)) continue;

					int depth = solidTop - y;
					if (depth == 0) {
						world.setBlockState(m, dust, 2);
					} else if (depth <= 3) {
						world.setBlockState(m, ice, 2);
					} else if (depth <= 10) {
						world.setBlockState(m, ((y / 3) & 1) == 0 ? ice : stone, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				if (canyonT > 0.05f) {
					carveCanyonColumn(world, m, x, z, solidTop, bottomY, canyonT, ice, stone, denseTi, random);
				}
			}
		}

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				if (canyonStrength(x, z) <= 0f && !isNearCanyon(x, z, 2)) continue;
				placeWallCrystals(world, m, x, z, bottomY, crystal, random);
			}
		}
		return true;
	}

	/** 0 outside canyons; up to 1 at Veneneia / Inverness centers. */
	public static float canyonStrength(int x, int z) {
		float ven = bandStrength(Math.floorMod(x + z / 3, 220), 110, 10);
		float inv = bandStrength(Math.floorMod(x * 2 - z, 280), 140, 8);
		return Math.max(ven, inv);
	}

	private static float bandStrength(int pos, int center, int halfWidth) {
		int d = Math.abs(pos - center);
		if (d >= halfWidth) return 0f;
		return 1f - (d / (float) halfWidth);
	}

	public static boolean isCanyon(int x, int z) {
		return canyonStrength(x, z) > 0.15f;
	}

	public static boolean isNearCanyon(int x, int z, int radius) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (canyonStrength(x + dx, z + dz) > 0.1f) return true;
			}
		}
		return false;
	}

	public static boolean isAbsoluteZeroZone(int x, int y, int z) {
		float t = canyonStrength(x, z);
		if (t < 0.35f) return false;
		return y < 50;
	}

	private static void carveCanyonColumn(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int surfaceY, int bottomY, float strength,
			BlockState ice, BlockState stone, BlockState denseTi, Random random) {
		int maxDepth = 22 + Math.round(28 * strength); // 22–50 into mountain mass
		int floorY = Math.max(bottomY + 12, surfaceY - maxDepth);
		for (int y = surfaceY; y > floorY; y--) {
			m.set(x, y, z);
			if (world.getBlockState(m).isOf(Blocks.BEDROCK)) continue;
			world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
		}

		for (int dy = 0; dy <= 3; dy++) {
			m.set(x, floorY - dy, z);
			if (world.getBlockState(m).isOf(Blocks.BEDROCK)) continue;
			if (dy == 0) {
				world.setBlockState(m, ice, 2);
			} else if (dy <= 2 && strength > 0.55f && random.nextFloat() < 0.28f) {
				world.setBlockState(m, denseTi, 2);
			} else {
				world.setBlockState(m, ((floorY - dy) / 2 & 1) == 0 ? ice : stone, 2);
			}
		}
	}

	private static void placeWallCrystals(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int bottomY, BlockState crystal, Random random) {
		int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
		int minY = Math.max(bottomY + 10, top - 56);
		for (int y = minY; y < top - 2; y++) {
			m.set(x, y, z);
			if (!world.getBlockState(m).isAir()) continue;
			if (!hasSheerWall(world, x, y, z)) continue;
			if (random.nextFloat() > 0.045f) continue;
			BlockPos wall = adjacentWall(world, x, y, z);
			if (wall == null) continue;
			BlockState host = world.getBlockState(wall);
			if (host.isOf(Blocks.BEDROCK) || host.isAir()) continue;
			if (!host.isOf(GCBlocks.MIRANDA_STONE) && !host.isOf(GCBlocks.MIRANDA_ICE)
					&& !host.isOf(GCBlocks.MIRANDA_DUST)) continue;
			world.setBlockState(wall, crystal, 2);
		}
	}

	private static boolean hasSheerWall(StructureWorldAccess world, int x, int y, int z) {
		return isSolid(world, x + 1, y, z) || isSolid(world, x - 1, y, z)
				|| isSolid(world, x, y, z + 1) || isSolid(world, x, y, z - 1);
	}

	private static BlockPos adjacentWall(StructureWorldAccess world, int x, int y, int z) {
		if (isSolid(world, x + 1, y, z)) return new BlockPos(x + 1, y, z);
		if (isSolid(world, x - 1, y, z)) return new BlockPos(x - 1, y, z);
		if (isSolid(world, x, y, z + 1)) return new BlockPos(x, y, z + 1);
		if (isSolid(world, x, y, z - 1)) return new BlockPos(x, y, z - 1);
		return null;
	}

	private static boolean isSolid(StructureWorldAccess world, int x, int y, int z) {
		BlockState s = world.getBlockState(new BlockPos(x, y, z));
		return !s.isAir() && !s.getCollisionShape(world, new BlockPos(x, y, z)).isEmpty();
	}

	private static int findSolidTop(StructureWorldAccess world, BlockPos.Mutable m,
			int x, int z, int fromY, int bottomY) {
		for (int y = fromY; y > bottomY; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (s.isAir() || isFluid(s) || s.isOf(Blocks.BEDROCK)) continue;
			if (!s.getCollisionShape(world, m).isEmpty()) return y;
		}
		return bottomY;
	}

	/** Overworld/amplified fillers that must not remain on Miranda. */
	private static boolean isVanillaTerrain(BlockState s) {
		return s.isOf(Blocks.STONE)
				|| s.isOf(Blocks.DEEPSLATE)
				|| s.isOf(Blocks.GRANITE)
				|| s.isOf(Blocks.DIORITE)
				|| s.isOf(Blocks.ANDESITE)
				|| s.isOf(Blocks.TUFF)
				|| s.isOf(Blocks.CALCITE)
				|| s.isOf(Blocks.DIRT)
				|| s.isOf(Blocks.GRASS_BLOCK)
				|| s.isOf(Blocks.DIRT_PATH)
				|| s.isOf(Blocks.COARSE_DIRT)
				|| s.isOf(Blocks.ROOTED_DIRT)
				|| s.isOf(Blocks.PODZOL)
				|| s.isOf(Blocks.MYCELIUM)
				|| s.isOf(Blocks.GRAVEL)
				|| s.isOf(Blocks.SAND)
				|| s.isOf(Blocks.RED_SAND)
				|| s.isOf(Blocks.SANDSTONE)
				|| s.isOf(Blocks.RED_SANDSTONE)
				|| s.isOf(Blocks.CLAY)
				|| s.isOf(Blocks.MUD)
				|| s.isOf(Blocks.SNOW)
				|| s.isOf(Blocks.SNOW_BLOCK)
				|| s.isOf(Blocks.POWDER_SNOW)
				|| s.isOf(Blocks.ICE)
				|| s.isOf(Blocks.PACKED_ICE)
				|| s.isOf(Blocks.BLUE_ICE)
				|| s.isOf(Blocks.COBBLESTONE)
				|| s.isOf(Blocks.MOSS_BLOCK)
				|| s.isOf(Blocks.MOSSY_COBBLESTONE)
				|| s.isOf(Blocks.DRIPSTONE_BLOCK)
				|| s.isOf(Blocks.POINTED_DRIPSTONE)
				|| s.isOf(Blocks.COPPER_ORE)
				|| s.isOf(Blocks.IRON_ORE)
				|| s.isOf(Blocks.COAL_ORE)
				|| s.isOf(Blocks.GOLD_ORE)
				|| s.isOf(Blocks.REDSTONE_ORE)
				|| s.isOf(Blocks.LAPIS_ORE)
				|| s.isOf(Blocks.DIAMOND_ORE)
				|| s.isOf(Blocks.EMERALD_ORE)
				|| s.isOf(Blocks.DEEPSLATE_COPPER_ORE)
				|| s.isOf(Blocks.DEEPSLATE_IRON_ORE)
				|| s.isOf(Blocks.DEEPSLATE_COAL_ORE)
				|| s.isOf(Blocks.DEEPSLATE_GOLD_ORE)
				|| s.isOf(Blocks.DEEPSLATE_REDSTONE_ORE)
				|| s.isOf(Blocks.DEEPSLATE_LAPIS_ORE)
				|| s.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)
				|| s.isOf(Blocks.DEEPSLATE_EMERALD_ORE)
				|| s.isOf(Blocks.RAW_IRON_BLOCK)
				|| s.isOf(Blocks.RAW_COPPER_BLOCK)
				|| s.isOf(Blocks.RAW_GOLD_BLOCK)
				|| s.isOf(Blocks.AMETHYST_BLOCK)
				|| s.isOf(Blocks.BUDDING_AMETHYST)
				|| s.isOf(Blocks.OAK_LOG)
				|| s.isOf(Blocks.BIRCH_LOG)
				|| s.isOf(Blocks.SPRUCE_LOG)
				|| s.isOf(Blocks.JUNGLE_LOG)
				|| s.isOf(Blocks.ACACIA_LOG)
				|| s.isOf(Blocks.DARK_OAK_LOG)
				|| s.isOf(Blocks.MANGROVE_LOG)
				|| s.isOf(Blocks.CHERRY_LOG)
				|| s.isOf(Blocks.OAK_LEAVES)
				|| s.isOf(Blocks.BIRCH_LEAVES)
				|| s.isOf(Blocks.SPRUCE_LEAVES)
				|| s.isOf(Blocks.JUNGLE_LEAVES)
				|| s.isOf(Blocks.ACACIA_LEAVES)
				|| s.isOf(Blocks.DARK_OAK_LEAVES)
				|| s.isOf(Blocks.MANGROVE_LEAVES)
				|| s.isOf(Blocks.CHERRY_LEAVES)
				|| s.isOf(Blocks.AZALEA_LEAVES)
				|| s.isOf(Blocks.FLOWERING_AZALEA_LEAVES)
				|| s.isOf(Blocks.GRASS)
				|| s.isOf(Blocks.TALL_GRASS)
				|| s.isOf(Blocks.FERN)
				|| s.isOf(Blocks.LARGE_FERN)
				|| s.isOf(Blocks.DEAD_BUSH)
				|| s.isOf(Blocks.SEAGRASS)
				|| s.isOf(Blocks.TALL_SEAGRASS)
				|| s.isOf(Blocks.KELP)
				|| s.isOf(Blocks.KELP_PLANT)
				|| s.isOf(Blocks.SUGAR_CANE)
				|| s.isOf(Blocks.CACTUS)
				|| s.isOf(Blocks.VINE)
				|| s.isOf(Blocks.GLOW_LICHEN)
				|| s.isOf(Blocks.MOSS_CARPET)
				|| s.isOf(Blocks.SWEET_BERRY_BUSH)
				|| s.isOf(Blocks.BROWN_MUSHROOM)
				|| s.isOf(Blocks.RED_MUSHROOM)
				|| s.isOf(Blocks.LILY_PAD)
				|| s.isOf(Blocks.BUBBLE_COLUMN);
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)
				|| s.isOf(Blocks.BUBBLE_COLUMN)
				|| !s.getFluidState().isEmpty();
	}
}
