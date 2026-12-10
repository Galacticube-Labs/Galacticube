package ru.galacticube.content.station;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import ru.galacticube.content.GCDimensions;

/**
 * Craftable kit: in Earth Orbit, right-click a station block (or air while looking at one)
 * to bolt on a new sealed habitat module.
 */
public class StationModuleItem extends Item {
	public StationModuleItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		PlayerEntity player = context.getPlayer();
		if (world.isClient || player == null) return ActionResult.SUCCESS;
		if (!(world instanceof ServerWorld serverWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) {
			return ActionResult.PASS;
		}
		if (!serverWorld.getRegistryKey().equals(GCDimensions.EARTH_ORBIT_WORLD)) {
			serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_orbit_only"), true);
			return ActionResult.FAIL;
		}

		BlockPos against = context.getBlockPos();
		Direction facing = context.getSide();
		if (facing.getAxis() == Direction.Axis.Y) {
			facing = player.getHorizontalFacing();
		}
		boolean ok = OrbitalStationManager.placeExpansionModule(serverWorld, against, facing);
		if (!ok) {
			serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_blocked"), true);
			return ActionResult.FAIL;
		}
		if (!player.getAbilities().creativeMode) {
			context.getStack().decrement(1);
		}
		serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_built"), true);
		return ActionResult.CONSUME;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient) return TypedActionResult.success(stack);
		if (!(user instanceof ServerPlayerEntity serverPlayer) || !(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.pass(stack);
		}
		if (!serverWorld.getRegistryKey().equals(GCDimensions.EARTH_ORBIT_WORLD)) {
			serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_orbit_only"), true);
			return TypedActionResult.fail(stack);
		}
		// Ray along look: expand from nearest solid station block within 6 blocks
		BlockPos eye = BlockPos.ofFloored(user.getEyePos());
		Direction facing = user.getHorizontalFacing();
		BlockPos against = null;
		for (int i = 1; i <= 6; i++) {
			BlockPos p = eye.offset(facing, i);
			if (!serverWorld.getBlockState(p).isAir()) {
				against = p;
				break;
			}
		}
		if (against == null) {
			serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_need_wall"), true);
			return TypedActionResult.fail(stack);
		}
		boolean ok = OrbitalStationManager.placeExpansionModule(serverWorld, against, facing);
		if (!ok) {
			serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_blocked"), true);
			return TypedActionResult.fail(stack);
		}
		if (!user.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		serverPlayer.sendMessage(Text.translatable("message.galacticube.station.module_built"), true);
		return TypedActionResult.consume(stack);
	}
}
