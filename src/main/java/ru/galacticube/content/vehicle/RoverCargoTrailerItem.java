package ru.galacticube.content.vehicle;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import ru.galacticube.content.GCEntities;

/** Places a {@link RoverCargoTrailerEntity}. */
public class RoverCargoTrailerItem extends Item {
	public RoverCargoTrailerItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		if (!(world instanceof ServerWorld serverWorld)) return ActionResult.SUCCESS;
		BlockPos place = context.getBlockPos().offset(context.getSide());
		if (context.getSide() != Direction.UP) place = context.getBlockPos().up();
		if (!world.getBlockState(place).isAir()
				&& !world.getBlockState(place).getCollisionShape(world, place).isEmpty()) {
			return ActionResult.FAIL;
		}
		RoverCargoTrailerEntity trailer = GCEntities.ROVER_CARGO_TRAILER.create(serverWorld);
		if (trailer == null) return ActionResult.FAIL;
		float yaw = context.getPlayer() != null ? context.getPlayer().getYaw() : 0.0f;
		trailer.refreshPositionAndAngles(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, yaw, 0.0f);
		serverWorld.spawnEntity(trailer);
		ItemStack stack = context.getStack();
		if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return ActionResult.CONSUME;
	}
}
