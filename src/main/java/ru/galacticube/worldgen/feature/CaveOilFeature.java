package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCFluids;

/**
 * Underground oil blowouts: vertical jet from the cave floor. Fluid ticks are scheduled
 * so the jet can flow instead of freezing as floating source cubes.
 */
public class CaveOilFeature extends Feature<DefaultFeatureConfig> {
	public CaveOilFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random random = context.getRandom();
		BlockPos origin = context.getOrigin();
		BlockPos.Mutable mutable = new BlockPos.Mutable();

		for (int attempt = 0; attempt < 28; attempt++) {
			int x = origin.getX() + random.nextInt(16) - 8;
			int z = origin.getZ() + random.nextInt(16) - 8;
			int startY = Math.min(origin.getY() + random.nextInt(12), 48);
			startY = Math.max(startY, world.getBottomY() + 8);

			boolean found = false;
			int y = startY;
			for (int dy = 0; dy < 24; dy++) {
				y = startY - dy;
				if (y <= world.getBottomY() + 4) break;
				mutable.set(x, y, z);
				if (!isAir(world, mutable)) continue;
				BlockState floor = world.getBlockState(mutable.down());
				if (!floor.isSolidBlock(world, mutable.down())) continue;
				if (floor.isOf(Blocks.BEDROCK) || floor.isOf(GCBlocks.CRUDE_OIL)) continue;
				found = true;
				break;
			}
			if (!found) continue;

			int jetHeight = 4 + random.nextInt(5); // 4–8
			// Shaft 3 blocks into the cave floor under the jet
			for (int d = 1; d <= 3; d++) {
				mutable.set(x, y - d, z);
				placeOil(world, mutable);
			}
			mutable.set(x, y - 4, z);
			if (!world.getBlockState(mutable).isSolidBlock(world, mutable)) {
				world.setBlockState(mutable, Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
			}
			for (int h = 0; h < jetHeight; h++) {
				mutable.set(x, y + h, z);
				if (!isAir(world, mutable) && !world.getBlockState(mutable).isOf(GCBlocks.CRUDE_OIL)) break;
				placeOil(world, mutable);
			}

			for (Direction d : Direction.Type.HORIZONTAL) {
				mutable.set(x + d.getOffsetX(), y, z + d.getOffsetZ());
				if (isAir(world, mutable) && world.getBlockState(mutable.down()).isSolidBlock(world, mutable.down())) {
					placeOil(world, mutable);
				}
			}

			int splashY = y + Math.max(2, jetHeight - 2);
			for (Direction d : Direction.Type.HORIZONTAL) {
				if (random.nextFloat() > 0.55f) continue;
				mutable.set(x + d.getOffsetX(), splashY, z + d.getOffsetZ());
				if (isAir(world, mutable)) placeOil(world, mutable);
			}
			return true;
		}
		return false;
	}

	private static boolean isAir(StructureWorldAccess world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		return state.isAir() || state.isOf(Blocks.CAVE_AIR) || state.isOf(Blocks.VOID_AIR);
	}

	private static void placeOil(StructureWorldAccess world, BlockPos pos) {
		world.setBlockState(pos, GCBlocks.CRUDE_OIL.getDefaultState(), Block.NOTIFY_ALL);
		world.scheduleFluidTick(pos, GCFluids.STILL_CRUDE_OIL, GCFluids.STILL_CRUDE_OIL.getTickRate(world));
	}
}
