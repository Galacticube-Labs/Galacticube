package ru.galacticube.galacticson.worldgen;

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

import java.util.function.Supplier;

/** Mars-style shallow dust/stone surface replace for Galacticson planets. */
public class DustStoneSurfaceFeature extends Feature<DefaultFeatureConfig> {
	private static final int SURFACE_REPLACE_DEPTH = 32;
	private static final int FLUID_CLEAN_DEPTH = 96;

	private final Supplier<Block> dust;
	private final Supplier<Block> stone;

	public DustStoneSurfaceFeature(Codec<DefaultFeatureConfig> codec, Supplier<Block> dust, Supplier<Block> stone) {
		super(codec);
		this.dust = dust;
		this.stone = stone;
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		BlockPos.Mutable m = new BlockPos.Mutable();
		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();
		BlockState dustBlock = dust.get().getDefaultState();
		BlockState stoneBlock = stone.get().getDefaultState();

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
					if (isFluid(s)) world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}
				for (int y = surfaceY; y >= surfaceY - 3 && y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (s.getBlock().getTranslationKey().startsWith("block." + "galacticube_galacticson")) continue;
					world.setBlockState(m, dustBlock, 2);
				}
				for (int y = surfaceY - 4; y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (s.getBlock().getTranslationKey().startsWith("block." + "galacticube_galacticson")) continue;
					world.setBlockState(m, stoneBlock, 2);
				}
			}
		}
		return true;
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA) || !s.getFluidState().isEmpty();
	}
}
