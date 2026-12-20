package ru.galacticube.content.rocket;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.rocket.entity.RocketHitboxEntity;

public class LunarRocketBlock extends BlockWithEntity {
	public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;

	// The rocket itself is rendered by a BlockEntityRenderer.
	// For "one object" interaction/hitbox, we use a single invisible entity hitbox (2x2x5.5)
	// instead of multipart blocks.

	public LunarRocketBlock(Settings settings) {
		super(settings);
		this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
	}

	/**
	 * Sign of the 2×2 footprint along X for a given facing (+1 = +X cells, -1 = -X cells).
	 * Anchor block is always included; the rocket fills a 2×2 toward these signs.
	 */
	public static int footprintSignX(Direction facing) {
		return switch (facing) {
			case SOUTH, EAST -> -1;
			default -> 1; // NORTH, WEST
		};
	}

	/** Sign of the 2×2 footprint along Z. */
	public static int footprintSignZ(Direction facing) {
		return switch (facing) {
			case SOUTH, WEST -> -1;
			default -> 1; // NORTH, EAST
		};
	}

	/** World-space center of the 2×2 footprint relative to the anchor block origin (Y unused). */
	public static Vec3d footprintCenter(Direction facing) {
		int sx = footprintSignX(facing);
		int sz = footprintSignZ(facing);
		double cx = sx > 0 ? 1.0 : 0.0;
		double cz = sz > 0 ? 1.0 : 0.0;
		return new Vec3d(cx, 0.0, cz);
	}

	public static Direction facingOf(BlockState state) {
		return state.contains(FACING) ? state.get(FACING) : Direction.NORTH;
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		// Keep the base block targetable/breakable; entity hitbox is an additional interaction surface.
		return VoxelShapes.fullCube();
	}
	
	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		// Normal collision for the base block; this does not include the large rocket body.
		return VoxelShapes.fullCube();
	}

	@Override
	public VoxelShape getRaycastShape(BlockState state, BlockView world, BlockPos pos) {
		// Must be raycastable so players can interact/break even if the hitbox entity isn't targeted.
		return VoxelShapes.fullCube();
	}
	

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		// Use ENTITYBLOCK_ANIMATED for custom rendering
		// This allows BlockEntityRenderer to render the custom model
		// onUse should still work with this render type
		return BlockRenderType.ENTITYBLOCK_ANIMATED;
	}
	
	@Override
	public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
		// Block is non-opaque to allow custom rendering
		return true;
	}
	

	@Override
	public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		// BlockEntity will be created for all blocks initially
		// We'll remove it from surrounding blocks in onPlaced
		// This is necessary because we can't check the world here
		return new LunarRocketBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		if (world.isClient) return null;
		return checkType(type, GCBlockEntities.LUNAR_ROCKET, (w, p, s, be) -> LunarRocketBlockEntity.tickServer(w, p, s, be));
	}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		World world = ctx.getWorld();
		BlockPos pos = ctx.getBlockPos();
		// Rocket faces the player (vanilla chest / furnace style).
		Direction facing = ctx.getHorizontalPlayerFacing().getOpposite();

		if (!hasLaunchPad(world, pos, facing)) {
			return null;
		}

		// Check if 2x2x6 volume is clear (rocket is tall).
		// Allow the base position itself (will be replaced by the rocket block).
		int sx = footprintSignX(facing);
		int sz = footprintSignZ(facing);
		for (int ix = 0; ix <= 1; ix++) {
			for (int iz = 0; iz <= 1; iz++) {
				for (int dy = 0; dy <= 5; dy++) {
					int dx = ix * sx;
					int dz = iz * sz;
					if (dx == 0 && dz == 0 && dy == 0) continue;
					BlockPos p = pos.add(dx, dy, dz);
					BlockState s = world.getBlockState(p);
					if (!s.isAir()) {
						return null;
					}
				}
			}
		}

		return this.getDefaultState().with(FACING, facing);
	}

	@Override
	public BlockState rotate(BlockState state, BlockRotation rotation) {
		return state.with(FACING, rotation.rotate(state.get(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, BlockMirror mirror) {
		return state.rotate(mirror.getRotation(state.get(FACING)));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
	
	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable net.minecraft.entity.LivingEntity placer, net.minecraft.item.ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		if (world.isClient) return;
		ensureHitboxEntity((ServerWorld) world, pos);
	}
	
	@Override
	public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
		if (!world.isClient) {
			removeHitboxEntity((ServerWorld) world, pos);
		}
		super.onBreak(world, pos, state, player);
	}


	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		// Always allow interaction on client to show hand animation
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		
		// Server-side: seat player in rocket
		if (!(world instanceof ServerWorld serverWorld)) {
			return ActionResult.PASS;
		}
		if (!(player instanceof ServerPlayerEntity serverPlayer)) {
			return ActionResult.PASS;
		}

		// Get BlockEntity - it should always exist for this block
		BlockEntity be = world.getBlockEntity(pos);
		if (be == null) {
			// BlockEntity might not be loaded yet, try to get it
			world.getBlockEntity(pos);
			return ActionResult.PASS;
		}
		
		if (!(be instanceof LunarRocketBlockEntity rocketBe)) {
			return ActionResult.PASS;
		}

		// Sneak-use or holding rocket fuel → open fueling UI
		ItemStack held = player.getStackInHand(hand);
		if (player.isSneaking() || held.isOf(ru.galacticube.content.GCItems.ROCKET_FUEL)) {
			serverPlayer.openHandledScreen(new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory() {
				@Override
				public void writeScreenOpeningData(ServerPlayerEntity p, net.minecraft.network.PacketByteBuf buf) {
					buf.writeBlockPos(pos);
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

		// Seat player in rocket
		rocketBe.seatPlayer(serverPlayer);
		return ActionResult.CONSUME;
	}

	private static boolean hasLaunchPad(World world, BlockPos rocketPos, Direction facing) {
		int sx = footprintSignX(facing);
		int sz = footprintSignZ(facing);
		BlockPos below = rocketPos.down();
		for (int ix = 0; ix <= 1; ix++) {
			for (int iz = 0; iz <= 1; iz++) {
				BlockPos p = below.add(ix * sx, 0, iz * sz);
				BlockState s = world.getBlockState(p);
				if (s.isAir() || !s.isSolidBlock(world, p)) {
					return false;
				}
			}
		}
		return true;
	}

	public static void ensureHitboxEntity(ServerWorld world, BlockPos basePos) {
		Box box = new Box(basePos.getX() - 2, basePos.getY() - 1, basePos.getZ() - 2,
				basePos.getX() + 3, basePos.getY() + 8, basePos.getZ() + 3);
		boolean exists = !world.getEntitiesByType(GCEntities.ROCKET_HITBOX, box, e -> e.getBasePos().equals(basePos)).isEmpty();
		if (exists) return;

		BlockState state = world.getBlockState(basePos);
		Direction facing = facingOf(state);
		Vec3d center = footprintCenter(facing);

		RocketHitboxEntity e = new RocketHitboxEntity(GCEntities.ROCKET_HITBOX, world);
		e.setBasePos(basePos);
		e.refreshPositionAndAngles(basePos.getX() + center.x, basePos.getY(), basePos.getZ() + center.z,
				facing.asRotation(), 0.0f);
		world.spawnEntity(e);
	}

	public static void removeHitboxEntity(ServerWorld world, BlockPos basePos) {
		Box box = new Box(basePos.getX() - 2, basePos.getY() - 1, basePos.getZ() - 2,
				basePos.getX() + 3, basePos.getY() + 8, basePos.getZ() + 3);
		for (RocketHitboxEntity e : world.getEntitiesByType(GCEntities.ROCKET_HITBOX, box, ent -> ent.getBasePos().equals(basePos))) {
			e.discard();
		}
	}
}
