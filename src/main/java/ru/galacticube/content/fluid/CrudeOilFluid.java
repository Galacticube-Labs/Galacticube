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

/**
 * Crude oil — black opaque water-like fluid, high viscosity (slow tick + short flow).
 */
public abstract class CrudeOilFluid extends FlowableFluid {
	@Override
	public Fluid getFlowing() {
		return GCFluids.FLOWING_CRUDE_OIL;
	}

	@Override
	public Fluid getStill() {
		return GCFluids.STILL_CRUDE_OIL;
	}

	@Override
	public Item getBucketItem() {
		return GCItems.CRUDE_OIL_BUCKET;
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

	/** Slower than water (4), still spreads into open space. */
	@Override
	protected int getFlowSpeed(WorldView world) {
		return 2;
	}

	/** Viscous but reaches neighbors (water=1). */
	@Override
	protected int getLevelDecreasePerBlock(WorldView world) {
		return 1;
	}

	/** High viscosity: slower than water (5), a bit faster than lava (30). */
	@Override
	public int getTickRate(WorldView world) {
		return 25;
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
		return GCBlocks.CRUDE_OIL.getDefaultState()
				.with(net.minecraft.state.property.Properties.LEVEL_15, getBlockStateLevel(state));
	}

	@Override
	public boolean matchesType(Fluid fluid) {
		return fluid == getStill() || fluid == getFlowing();
	}

	public static class Still extends CrudeOilFluid {
		@Override
		public boolean isStill(FluidState state) {
			return true;
		}

		@Override
		public int getLevel(FluidState state) {
			return 8;
		}
	}

	public static class Flowing extends CrudeOilFluid {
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
