package ru.galacticube.content.items;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Opens the Galacticube mission log (all progression steps). */
public class MissionLogItem extends Item {
	public static Runnable CLIENT_OPEN = () -> {};

	public MissionLogItem(Settings settings) {
		super(settings.maxCount(1));
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if (world.isClient) {
			CLIENT_OPEN.run();
		}
		return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
	}
}
