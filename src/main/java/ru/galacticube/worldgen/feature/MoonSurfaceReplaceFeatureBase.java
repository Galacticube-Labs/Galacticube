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

/**
 * Базовый класс для замены поверхности спутников/планет
 */
public abstract class MoonSurfaceReplaceFeatureBase extends Feature<DefaultFeatureConfig> {
	// Keep surface replacement shallow for performance, but clean fluids deeper to avoid water in caves.
	private static final int SURFACE_REPLACE_DEPTH = 32;
	private static final int FLUID_CLEAN_DEPTH = 128;

	public MoonSurfaceReplaceFeatureBase(Codec<DefaultFeatureConfig> configCodec) {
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

		// Получаем блоки для замены один раз
		BlockState dustBlock = getDustBlock();
		BlockState stoneBlock = getStoneBlock();

		// Оптимизация: проверяем только поверхностные блоки и ограничиваем глубину
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;

				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				// Ограничиваем глубину замены - только до SURFACE_REPLACE_DEPTH блоков от поверхности
				int minY = Math.max(bottomY + 1, surfaceY - SURFACE_REPLACE_DEPTH);
				// Но чистим воду/лаву глубже, чтобы не было океанов/каверн с водой
				int fluidMinY = Math.max(bottomY + 1, surfaceY - FLUID_CLEAN_DEPTH);
				for (int y = surfaceY; y >= fluidMinY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}
				
				// Заменяем только поверхностные слои (пыль)
				for (int y = surfaceY; y >= surfaceY - 3 && y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (!s.isAir() && !s.isOf(Blocks.BEDROCK)) {
						if (isFluid(s)) {
							world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						} else if (!SurfaceReplaceUtil.isModBlock(s)) {
							world.setBlockState(m, dustBlock, 2);
						}
					}
				}
				
				// Заменяем камень только в ограниченной глубине
				for (int y = surfaceY - 4; y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;
					
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					} else {
						world.setBlockState(m, stoneBlock, 2);
					}
				}
			}
		}
		return true;
	}

	protected abstract BlockState getDustBlock();
	protected abstract BlockState getStoneBlock();

	private static boolean isFluid(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.WATER || b == Blocks.LAVA;
	}
}
