package ru.galacticube.content.rocket;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Invisible multipart "hitbox" blocks for the 2x2x5.5 rocket.
 * These blocks provide proper per-block voxel shapes (0..1 range) and proxy interaction/breaking to the
 * main rocket block at the base position.
 */
public class RocketHitboxBlock extends Block {
	public static final IntProperty PART_X = IntProperty.of("part_x", 0, 1);
	public static final IntProperty PART_Z = IntProperty.of("part_z", 0, 1);
	public static final IntProperty PART_Y = IntProperty.of("part_y", 0, 5); // 6 blocks tall (top is half-height)

	public RocketHitboxBlock(Settings settings) {
		super(settings);
		this.setDefaultState(this.getStateManager().getDefaultState()
				.with(PART_X, 0)
				.with(PART_Z, 0)
				.with(PART_Y, 0));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(PART_X, PART_Z, PART_Y);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.INVISIBLE;
	}

	@Override
	public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
		return true;
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return shapeFor(state);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		// IMPORTANT: no physical collision.
		// These blocks exist to provide precise *hitboxes* for outline/raycast and to proxy interactions.
		// If they collide, they can push a seated player out of the rocket center, causing jitter.
		return VoxelShapes.empty();
	}

	@Override
	public VoxelShape getRaycastShape(BlockState state, BlockView world, BlockPos pos) {
		return shapeFor(state);
	}

	private static VoxelShape shapeFor(BlockState state) {
		int py = state.get(PART_Y);
		int px = state.get(PART_X);
		int pz = state.get(PART_Z);

		// Simple but stable approximation:
		// - Y 0..3: full column
		// - Y 4: slightly inset towards center
		// - Y 5: strongly inset towards center + half block height (matches 5.5 total)
		double minX = 0.0, maxX = 1.0, minZ = 0.0, maxZ = 1.0, minY = 0.0, maxY = 1.0;

		if (py == 4) {
			double inset = 0.20;
			if (px == 0) minX = inset; else maxX = 1.0 - inset;
			if (pz == 0) minZ = inset; else maxZ = 1.0 - inset;
		} else if (py == 5) {
			double inset = 0.35;
			if (px == 0) minX = inset; else maxX = 1.0 - inset;
			if (pz == 0) minZ = inset; else maxZ = 1.0 - inset;
			maxY = 0.5;
		}

		return VoxelShapes.cuboid(minX, minY, minZ, maxX, maxY, maxZ);
	}

	private static BlockPos getBasePos(BlockState state, BlockPos pos) {
		return pos.add(-state.get(PART_X), -state.get(PART_Y), -state.get(PART_Z));
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient) return ActionResult.SUCCESS;
		if (!(world instanceof ServerWorld)) return ActionResult.PASS;
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;

		BlockPos basePos = getBasePos(state, pos);
		var be = world.getBlockEntity(basePos);
		if (be instanceof LunarRocketBlockEntity rocketBe) {
			ItemStack held = player.getStackInHand(hand);
			if (player.isSneaking() || held.isOf(ru.galacticube.content.GCItems.ROCKET_FUEL)) {
				serverPlayer.openHandledScreen(new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory() {
					@Override
					public void writeScreenOpeningData(ServerPlayerEntity p, net.minecraft.network.PacketByteBuf buf) {
						buf.writeBlockPos(basePos);
					}

					@Override
					public net.minecraft.text.Text getDisplayName() {
						return net.minecraft.text.Text.translatable("gui.galacticube.rocket_fuel");
					}

					@Override
					public net.minecraft.screen.ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory inv, net.minecraft.entity.player.PlayerEntity p) {
						return new RocketFuelScreenHandler(syncId, inv, rocketBe,
								new net.minecraft.screen.ArrayPropertyDelegate(2));
					}
				});
				return ActionResult.CONSUME;
			}
			rocketBe.seatPlayer(serverPlayer);
			return ActionResult.CONSUME;
		}
		return ActionResult.PASS;
	}

	@Override
	public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
		// Breaking any hitbox part breaks the main rocket block.
		BlockPos basePos = getBasePos(state, pos);
		if (!world.isClient) {
			BlockState baseState = world.getBlockState(basePos);
			// Avoid recursion if base is already gone.
			if (!(baseState.getBlock() instanceof RocketHitboxBlock) && baseState.getBlock() instanceof LunarRocketBlock) {
				world.breakBlock(basePos, true, player);
				return;
			}
		}
		super.onBreak(world, pos, state, player);
	}
}

