package ru.galacticube.content.station;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCDimensions;

/**
 * Heart of an orbital station — placing one in Earth Orbit deploys the starter habitat.
 */
public class StationCoreBlock extends Block {
	private static final VoxelShape SHAPE = VoxelShapes.cuboid(0.125, 0.0, 0.125, 0.875, 0.875, 0.875);

	public StationCoreBlock(Settings settings) {
		super(settings);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		if (world.isClient || !(world instanceof ServerWorld serverWorld)) return;
		if (!(placer instanceof ServerPlayerEntity player)) return;
		if (!serverWorld.getRegistryKey().equals(GCDimensions.EARTH_ORBIT_WORLD)) {
			player.sendMessage(Text.translatable("message.galacticube.station.core_orbit_only"), true);
			return;
		}
		OrbitalStationManager.deployAroundPlacedCore(serverWorld, pos, player);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
							  Hand hand, BlockHitResult hit) {
		if (world.isClient) return ActionResult.SUCCESS;
		if (!(player instanceof ServerPlayerEntity serverPlayer) || !(world instanceof ServerWorld serverWorld)) {
			return ActionResult.PASS;
		}
		if (!serverWorld.getRegistryKey().equals(GCDimensions.EARTH_ORBIT_WORLD)) {
			serverPlayer.sendMessage(Text.translatable("message.galacticube.station.core_orbit_only"), true);
			return ActionResult.CONSUME;
		}
		ItemStack held = player.getStackInHand(hand);
		if (held.getItem() instanceof StationModuleItem) {
			return ActionResult.PASS; // let the item handle expansion
		}
		serverPlayer.sendMessage(Text.translatable("message.galacticube.station.core_hint"), true);
		return ActionResult.CONSUME;
	}
}
