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
 * Ganymede: contrasting bright grooved ice vs dark ancient cratered terrain.
 * Sulci (parallel grooves) and ridges are carved by {@link GanymedeReliefFeature}.
 */
public class GanymedeSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public GanymedeSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		BlockPos.Mutable m = new BlockPos.Mutable();
		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();

		BlockState bright = GCBlocks.GANYMEDE_BRIGHT_ICE.getDefaultState();
		BlockState frost = GCBlocks.GANYMEDE_FROST.getDefaultState();
		BlockState ice = GCBlocks.GANYMEDE_ICE.getDefaultState();
		BlockState dark = GCBlocks.GANYMEDE_DARK.getDefaultState();
		BlockState groove = GCBlocks.GANYMEDE_GROOVE.getDefaultState();
		BlockState stone = GCBlocks.GANYMEDE_STONE.getDefaultState();

		boolean darkChunk = isDarkTerrain(startX + 8, startZ + 8);

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				boolean darkHere = darkChunk || isDarkTerrain(x, z);
				boolean onGroove = !darkHere && isGrooveBand(x, z);

				for (int y = surfaceY; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					if (s.isAir()) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					int depth = surfaceY - y;
					if (darkHere) {
						if (depth == 0) {
							world.setBlockState(m, random.nextFloat() < 0.12f ? ice : dark, 2);
						} else if (depth <= 4) {
							world.setBlockState(m, dark, 2);
						} else if (depth <= 12) {
							world.setBlockState(m, stone, 2);
						} else {
							world.setBlockState(m, stone, 2);
						}
					} else if (onGroove) {
						if (depth <= 1) {
							world.setBlockState(m, groove, 2);
						} else if (depth <= 6) {
							world.setBlockState(m, ice, 2);
						} else {
							world.setBlockState(m, stone, 2);
						}
					} else {
						if (depth == 0) {
							world.setBlockState(m, random.nextFloat() < 0.55f ? frost : bright, 2);
						} else if (depth <= 3) {
							world.setBlockState(m, bright, 2);
						} else if (depth <= 8) {
							world.setBlockState(m, ice, 2);
						} else {
							world.setBlockState(m, stone, 2);
						}
					}
				}
			}
		}
		GanymedeReliefFeature.removeFloatingIce(world, startX, startZ, bottomY);
		return true;
	}

	/** Dark ancient terrain patches (~1/5 of cells). */
	public static boolean isDarkTerrain(int x, int z) {
		int cellX = Math.floorDiv(x, 128);
		int cellZ = Math.floorDiv(z, 128);
		int h = Math.floorMod(cellX * 374761393 + cellZ * 668265263, 5);
		if (h != 0 && h != 2) return false;
		int lx = Math.floorMod(x, 128);
		int lz = Math.floorMod(z, 128);
		return lx > 10 && lx < 118 && lz > 10 && lz < 118;
	}

	/** Long parallel sulci — two intersecting groove families. */
	public static boolean isGrooveBand(int x, int z) {
		int bandA = Math.floorMod(z + x / 6, 40);
		int bandB = Math.floorMod(x - z / 5, 52);
		boolean a = bandA < 3 || bandA > 37;
		boolean b = bandB < 2 || bandB > 49;
		return a || b;
	}

	/** True on the groove trough center (for digging). */
	public static boolean isGrooveTrough(int x, int z) {
		int bandA = Math.floorMod(z + x / 6, 40);
		int bandB = Math.floorMod(x - z / 5, 52);
		return bandA == 0 || bandA == 39 || bandB == 0 || bandB == 51;
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA) || !s.getFluidState().isEmpty();
	}
}
