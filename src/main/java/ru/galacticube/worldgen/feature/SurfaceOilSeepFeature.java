package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCFluids;

/**
 * Surface crude-oil fountains: vertical oil jet with splash. Fluid ticks are scheduled
 * so mid-air sources actually flow instead of freezing in place.
 */
public class SurfaceOilSeepFeature extends Feature<DefaultFeatureConfig> {
	public SurfaceOilSeepFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random random = context.getRandom();
		BlockPos origin = context.getOrigin();

		int x = origin.getX();
		int z = origin.getZ();
		int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
		BlockPos.Mutable m = new BlockPos.Mutable(x, surfaceY - 1, z);
		BlockState ground = world.getBlockState(m);
		if (!isSoftGround(ground) && !ground.isOf(Blocks.STONE) && !ground.isOf(Blocks.DEEPSLATE)
				&& !ground.isOf(Blocks.GRANITE) && !ground.isOf(Blocks.ANDESITE)
				&& !ground.isOf(Blocks.DIORITE) && !ground.isOf(Blocks.TUFF)) {
			return false;
		}

		int jetHeight = 5 + random.nextInt(5); // 5–9
		int deep = 3; // shaft below the vent
		m.set(x, surfaceY - 1 - deep - 1, z);
		if (!world.getBlockState(m).isSolidBlock(world, m)) {
			world.setBlockState(m, Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
		}

		int rim = 1 + random.nextInt(2);
		for (int dx = -rim; dx <= rim; dx++) {
			for (int dz = -rim; dz <= rim; dz++) {
				if (dx == 0 && dz == 0) continue;
				if (dx * dx + dz * dz > rim * rim + 1) continue;
				m.set(x + dx, surfaceY - 1, z + dz);
				BlockState s = world.getBlockState(m);
				if (isSoftGround(s) || s.isSolidBlock(world, m)) {
					world.setBlockState(m, Blocks.COARSE_DIRT.getDefaultState(), Block.NOTIFY_LISTENERS);
				}
			}
		}

		// Vent + 3 blocks deeper into the ground
		for (int d = 0; d <= deep; d++) {
			m.set(x, surfaceY - 1 - d, z);
			placeOil(world, m);
		}
		for (int dy = 0; dy < jetHeight; dy++) {
			m.set(x, surfaceY + dy, z);
			if (!canReplace(world, m)) break;
			placeOil(world, m);
		}

		int splashY = surfaceY + Math.max(2, jetHeight - 2);
		for (Direction d : Direction.Type.HORIZONTAL) {
			m.set(x + d.getOffsetX(), splashY, z + d.getOffsetZ());
			if (canReplace(world, m)) {
				placeOil(world, m);
			}
			if (random.nextBoolean()) {
				m.move(0, 1, 0);
				if (canReplace(world, m)) {
					placeOil(world, m);
				}
			}
		}

		for (Direction d : Direction.Type.HORIZONTAL) {
			m.set(x + d.getOffsetX(), surfaceY, z + d.getOffsetZ());
			if (canReplace(world, m) && world.getBlockState(m.down()).isSolidBlock(world, m.down())) {
				placeOil(world, m);
			}
		}
		return true;
	}

	private static void placeOil(StructureWorldAccess world, BlockPos pos) {
		world.setBlockState(pos, GCBlocks.CRUDE_OIL.getDefaultState(), Block.NOTIFY_ALL);
		world.scheduleFluidTick(pos, GCFluids.STILL_CRUDE_OIL, GCFluids.STILL_CRUDE_OIL.getTickRate(world));
	}

	private static boolean canReplace(StructureWorldAccess world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		return state.isAir()
				|| state.isOf(Blocks.CAVE_AIR)
				|| state.isOf(Blocks.SNOW)
				|| state.isOf(Blocks.GRASS)
				|| state.isOf(Blocks.TALL_GRASS)
				|| state.isOf(Blocks.DEAD_BUSH)
				|| state.getFluidState().isEmpty() && !state.isSolidBlock(world, pos) && state.getCollisionShape(world, pos).isEmpty();
	}

	private static boolean isSoftGround(BlockState state) {
		return state.isOf(Blocks.SAND)
				|| state.isOf(Blocks.RED_SAND)
				|| state.isOf(Blocks.DIRT)
				|| state.isOf(Blocks.GRASS_BLOCK)
				|| state.isOf(Blocks.COARSE_DIRT)
				|| state.isOf(Blocks.PODZOL)
				|| state.isOf(Blocks.MUD)
				|| state.isOf(Blocks.CLAY)
				|| state.isOf(Blocks.TERRACOTTA)
				|| state.isOf(Blocks.ORANGE_TERRACOTTA)
				|| state.isOf(Blocks.RED_TERRACOTTA)
				|| state.isOf(Blocks.YELLOW_TERRACOTTA)
				|| state.isOf(Blocks.BROWN_TERRACOTTA)
				|| state.isOf(Blocks.WHITE_TERRACOTTA)
				|| state.isOf(Blocks.LIGHT_GRAY_TERRACOTTA);
	}
}
