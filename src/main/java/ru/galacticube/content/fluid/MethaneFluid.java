package ru.galacticube.content.fluid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCFluids;
import ru.galacticube.content.GCItems;

/** Liquid methane — flows like water, yellow tint on client. */
public abstract class MethaneFluid extends FlowableFluid {
	@Override
	public Fluid getFlowing() {
		return GCFluids.FLOWING_METHANE;
	}

	@Override
	public Fluid getStill() {
		return GCFluids.STILL_METHANE;
	}

	@Override
	public Item getBucketItem() {
		return GCItems.METHANE_BUCKET;
	}

	@Override
	protected boolean isInfinite(World world) {
		return false;
	}

	@Override
	protected void beforeBreakingBlock(WorldAccess world, BlockPos pos, BlockState state) {
		BlockEntity be = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
		Block.dropStacks(state, world, pos, be);
	}

	@Override
	protected int getFlowSpeed(WorldView world) {
		return 3;
	}

	@Override
	protected int getLevelDecreasePerBlock(WorldView world) {
		return 1;
	}

	@Override
	public int getTickRate(WorldView world) {
		return 8;
	}

	@Override
	protected float getBlastResistance() {
		return 100.0f;
	}

	@Override
	protected boolean canBeReplacedWith(FluidState state, BlockView world, BlockPos pos, Fluid fluid, Direction direction) {
		return false;
	}

	@Override
	protected BlockState toBlockState(FluidState state) {
		return GCBlocks.METHANE_LAKE.getDefaultState()
				.with(net.minecraft.state.property.Properties.LEVEL_15, getBlockStateLevel(state));
	}

	@Override
	public boolean matchesType(Fluid fluid) {
		return fluid == getStill() || fluid == getFlowing();
	}

	public static class Still extends MethaneFluid {
		@Override
		public boolean isStill(FluidState state) {
			return true;
		}

		@Override
		public int getLevel(FluidState state) {
			return 8;
		}
	}

	public static class Flowing extends MethaneFluid {
		@Override
		protected void appendProperties(StateManager.Builder<Fluid, FluidState> builder) {
			super.appendProperties(builder);
			builder.add(LEVEL);
		}

		@Override
		public boolean isStill(FluidState state) {
			return false;
		}

		@Override
		public int getLevel(FluidState state) {
			return state.get(LEVEL);
		}
	}
}
