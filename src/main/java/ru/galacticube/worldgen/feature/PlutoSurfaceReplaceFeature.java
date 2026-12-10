package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

public class PlutoSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	private static final int SURFACE_REPLACE_DEPTH = 32;
	private static final int FLUID_CLEAN_DEPTH = 128;

	public PlutoSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState nitrogenIce = GCBlocks.NITROGEN_ICE.getDefaultState();
		BlockState plutoIce = GCBlocks.PLUTO_ICE.getDefaultState();
		BlockState plutoStone = GCBlocks.PLUTO_STONE.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;

				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				int minY = Math.max(bottomY + 1, surfaceY - SURFACE_REPLACE_DEPTH);
				int fluidMinY = Math.max(bottomY + 1, surfaceY - FLUID_CLEAN_DEPTH);
				for (int y = surfaceY; y >= fluidMinY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}
				
				// Top layer - nitrogen ice
				for (int y = surfaceY; y >= surfaceY - 1 && y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (!s.isAir() && !s.isOf(Blocks.BEDROCK)) {
						if (isFluid(s)) {
							world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						} else if (!SurfaceReplaceUtil.isModBlock(s)) {
							world.setBlockState(m, nitrogenIce, 2);
						}
					}
				}
				
				// Second layer - pluto ice
				for (int y = surfaceY - 2; y >= surfaceY - 4 && y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;
					
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					} else {
						world.setBlockState(m, plutoIce, 2);
					}
				}
				
				// Deeper - pluto stone
				for (int y = surfaceY - 5; y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;
					
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					} else {
						world.setBlockState(m, plutoStone, 2);
					}
				}
			}
		}
		return true;
	}

	private static boolean isFluid(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.WATER || b == Blocks.LAVA;
	}
}

