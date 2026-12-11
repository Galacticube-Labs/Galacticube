package ru.galacticube.content.energy;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCBlocks;

/**
 * Thin conduit with automatic 6-way connections to other cables and energy machines.
 */
public class EnergyCableBlock extends Block {
	public static final BooleanProperty NORTH = Properties.NORTH;
	public static final BooleanProperty EAST = Properties.EAST;
	public static final BooleanProperty SOUTH = Properties.SOUTH;
	public static final BooleanProperty WEST = Properties.WEST;
	public static final BooleanProperty UP = Properties.UP;
	public static final BooleanProperty DOWN = Properties.DOWN;

	private static final VoxelShape CORE = Block.createCuboidShape(6, 6, 6, 10, 10, 10);
	private static final VoxelShape ARM_N = Block.createCuboidShape(6, 6, 0, 10, 10, 6);
	private static final VoxelShape ARM_S = Block.createCuboidShape(6, 6, 10, 10, 10, 16);
	private static final VoxelShape ARM_W = Block.createCuboidShape(0, 6, 6, 6, 10, 10);
	private static final VoxelShape ARM_E = Block.createCuboidShape(10, 6, 6, 16, 10, 10);
	private static final VoxelShape ARM_D = Block.createCuboidShape(6, 0, 6, 10, 6, 10);
	private static final VoxelShape ARM_U = Block.createCuboidShape(6, 10, 6, 10, 16, 10);

	public EnergyCableBlock(Settings settings) {
		super(settings);
		setDefaultState(getStateManager().getDefaultState()
				.with(NORTH, false).with(EAST, false).with(SOUTH, false)
				.with(WEST, false).with(UP, false).with(DOWN, false));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
	}

	@Nullable
	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return withConnections(getDefaultState(), ctx.getWorld(), ctx.getBlockPos());
	}

	@Override
	public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
												WorldAccess world, BlockPos pos, BlockPos neighborPos) {
		return withConnections(state, world, pos);
	}

	private static BlockState withConnections(BlockState state, WorldAccess world, BlockPos pos) {
		return state
				.with(NORTH, canConnect(world, pos, Direction.NORTH))
				.with(SOUTH, canConnect(world, pos, Direction.SOUTH))
				.with(EAST, canConnect(world, pos, Direction.EAST))
				.with(WEST, canConnect(world, pos, Direction.WEST))
				.with(UP, canConnect(world, pos, Direction.UP))
				.with(DOWN, canConnect(world, pos, Direction.DOWN));
	}

	public static boolean canConnect(WorldAccess world, BlockPos pos, Direction dir) {
		BlockPos np = pos.offset(dir);
		BlockState ns = world.getBlockState(np);
		if (ns.isOf(GCBlocks.ENERGY_CABLE)) return true;
		// Known GE machines — connect even if the BE is not synced yet on the client.
		if (ns.isOf(GCBlocks.SOLAR_PANEL)
				|| ns.isOf(GCBlocks.COAL_GENERATOR)
				|| ns.isOf(GCBlocks.CHARGER)) {
			return true;
		}
		BlockEntity be = world.getBlockEntity(np);
		return be instanceof EnergyHolder;
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		VoxelShape shape = CORE;
		if (state.get(NORTH)) shape = VoxelShapes.union(shape, ARM_N);
		if (state.get(SOUTH)) shape = VoxelShapes.union(shape, ARM_S);
		if (state.get(WEST)) shape = VoxelShapes.union(shape, ARM_W);
		if (state.get(EAST)) shape = VoxelShapes.union(shape, ARM_E);
		if (state.get(DOWN)) shape = VoxelShapes.union(shape, ARM_D);
		if (state.get(UP)) shape = VoxelShapes.union(shape, ARM_U);
		return shape;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return getOutlineShape(state, world, pos, context);
	}
}
