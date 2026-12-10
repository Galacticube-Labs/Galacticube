package ru.galacticube.content;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap;
import ru.galacticube.content.GCDimensions;

public class ReturnCapsuleItem extends Item {
	public ReturnCapsuleItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient) return TypedActionResult.success(stack);

		if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(stack);
		if (!player.getWorld().getRegistryKey().equals(GCDimensions.MOON_WORLD)) {
			player.sendMessage(Text.translatable("message.galacticube.return_capsule_only_moon"), true);
			return TypedActionResult.fail(stack);
		}

		ServerWorld overworld = player.getServer().getOverworld();

		BlockPos target = player.getSpawnPointPosition();
		if (target == null) {
			target = overworld.getSpawnPos();
		}

		int x = target.getX();
		int z = target.getZ();
		overworld.getChunk(x >> 4, z >> 4); // ensure generated
		int y = overworld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) + 2;

		player.teleport(overworld, x + 0.5, y, z + 0.5, player.getYaw(), player.getPitch());
		if (!player.isCreative()) stack.decrement(1);

		return TypedActionResult.success(stack);
	}
}



