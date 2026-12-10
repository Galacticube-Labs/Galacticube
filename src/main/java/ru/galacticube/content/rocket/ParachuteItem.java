package ru.galacticube.content.rocket;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import ru.galacticube.content.rocket.entity.ParachuteEntity;

/** Deploys a real parachute entity (Ad Astra–style canopy), not Slow Falling. */
public class ParachuteItem extends Item {
	public ParachuteItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(user instanceof ServerPlayerEntity player) || !(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.pass(stack);
		}
		if (player.getVehicle() instanceof ParachuteEntity
				|| player.getVehicle() instanceof ru.galacticube.content.rocket.entity.LandingModuleEntity) {
			return TypedActionResult.fail(stack);
		}
		if (player.isOnGround() || player.getAbilities().flying) {
			player.sendMessage(Text.translatable("message.galacticube.parachute.need_air"), true);
			return TypedActionResult.fail(stack);
		}

		ParachuteEntity.deployFor(player, serverWorld);
		serverWorld.playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
				SoundCategory.PLAYERS, 1.0f, 0.9f);
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return TypedActionResult.success(stack);
	}
}
