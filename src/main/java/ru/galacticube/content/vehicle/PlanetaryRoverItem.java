package ru.galacticube.content.vehicle;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.GCSounds;

/** Places a {@link PlanetaryRoverEntity} on top of the clicked block. */
public class PlanetaryRoverItem extends Item {
	public PlanetaryRoverItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		if (!(world instanceof ServerWorld serverWorld)) {
			return ActionResult.SUCCESS;
		}
		BlockPos place = context.getBlockPos().offset(context.getSide());
		if (context.getSide() != Direction.UP) {
			place = context.getBlockPos().up();
		}
		if (!world.getBlockState(place).isAir() && !world.getBlockState(place).getCollisionShape(world, place).isEmpty()) {
			return ActionResult.FAIL;
		}

		PlanetaryRoverEntity rover = GCEntities.PLANETARY_ROVER.create(serverWorld);
		if (rover == null) return ActionResult.FAIL;
		float yaw = context.getPlayer() != null ? context.getPlayer().getYaw() : 0.0f;
		rover.refreshPositionAndAngles(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, yaw, 0.0f);
		serverWorld.spawnEntity(rover);
		serverWorld.playSound(null, place, GCSounds.ROVER_PLACE, SoundCategory.BLOCKS, 0.9f, 1.0f);

		ItemStack stack = context.getStack();
		if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return ActionResult.CONSUME;
	}
}
