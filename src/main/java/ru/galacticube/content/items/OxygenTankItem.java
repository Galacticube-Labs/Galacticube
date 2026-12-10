package ru.galacticube.content.items;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OxygenTankItem extends Item {
	public static final String NBT_OXYGEN = "oxygen";
	public static final String NBT_MAX_OXYGEN = "max_oxygen";
	public static final int DEFAULT_MAX_OXYGEN_SECONDS = 300;

	public OxygenTankItem(Settings settings) {
		super(settings.maxCount(1));
	}

	public static int getMaxOxygen(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		if (nbt != null && nbt.contains(NBT_MAX_OXYGEN)) {
			return Math.max(1, nbt.getInt(NBT_MAX_OXYGEN));
		}
		return DEFAULT_MAX_OXYGEN_SECONDS;
	}

	public static int getOxygen(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		int max = getMaxOxygen(stack);
		if (nbt == null || !nbt.contains(NBT_OXYGEN)) {
			return max;
		}
		return MathHelper.clamp(nbt.getInt(NBT_OXYGEN), 0, max);
	}

	public static void setOxygen(ItemStack stack, int oxygenSeconds) {
		int max = getMaxOxygen(stack);
		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.putInt(NBT_OXYGEN, MathHelper.clamp(oxygenSeconds, 0, max));
		nbt.putInt(NBT_MAX_OXYGEN, max);
	}

	public static boolean tryConsumeOxygen(ItemStack stack, int seconds) {
		if (seconds <= 0) return true;
		int o = getOxygen(stack);
		if (o < seconds) return false;
		setOxygen(stack, o - seconds);
		return true;
	}

	public static boolean isOxygenTank(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof OxygenTankItem;
	}

	@Override
	public boolean isItemBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getItemBarStep(ItemStack stack) {
		int o = getOxygen(stack);
		int max = getMaxOxygen(stack);
		return Math.round(13.0f * ((float) o / (float) max));
	}

	@Override
	public int getItemBarColor(ItemStack stack) {
		// Blue-ish
		return 0x2C75FF;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			int o = getOxygen(stack);
			int max = getMaxOxygen(stack);
			user.sendMessage(Text.translatable("message.galacticube.oxygen_tank_status", o, max), true);
			user.sendMessage(Text.translatable("message.galacticube.oxygen_tank_hint"), true);
		}
		return TypedActionResult.success(stack, world.isClient);
	}
}

