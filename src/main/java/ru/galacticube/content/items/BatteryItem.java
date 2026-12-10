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

public class BatteryItem extends Item {
	public static final String NBT_ENERGY = "energy";
	public static final String NBT_MAX_ENERGY = "max_energy";
	public static final int DEFAULT_MAX_ENERGY = 1000;

	private final int defaultMaxEnergy;

	public BatteryItem(Settings settings) {
		this(settings, DEFAULT_MAX_ENERGY);
	}

	public BatteryItem(Settings settings, int defaultMaxEnergy) {
		super(settings.maxCount(1));
		this.defaultMaxEnergy = Math.max(1, defaultMaxEnergy);
	}

	public int getDefaultMaxEnergy() {
		return defaultMaxEnergy;
	}

	public static int getMaxEnergy(ItemStack stack) {
		int itemMax = stack.getItem() instanceof BatteryItem battery
				? battery.getDefaultMaxEnergy()
				: DEFAULT_MAX_ENERGY;
		NbtCompound nbt = stack.getNbt();
		if (nbt != null && nbt.contains(NBT_MAX_ENERGY)) {
			// Never lock a high-capacity cell below its item tier (stale NBT from crafts/copies)
			return Math.max(itemMax, Math.max(1, nbt.getInt(NBT_MAX_ENERGY)));
		}
		return itemMax;
	}

	public static int getEnergy(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		int max = getMaxEnergy(stack);
		if (nbt == null || !nbt.contains(NBT_ENERGY)) {
			return max;
		}
		return MathHelper.clamp(nbt.getInt(NBT_ENERGY), 0, max);
	}

	public static void setEnergy(ItemStack stack, int energy) {
		int max = getMaxEnergy(stack);
		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.putInt(NBT_ENERGY, MathHelper.clamp(energy, 0, max));
		nbt.putInt(NBT_MAX_ENERGY, max);
	}

	public static boolean tryConsumeEnergy(ItemStack stack, int amount) {
		if (amount <= 0) return true;
		int e = getEnergy(stack);
		if (e < amount) return false;
		setEnergy(stack, e - amount);
		return true;
	}

	public static boolean isBattery(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof BatteryItem;
	}

	/**
	 * Best suit battery in inventory: prefer charge remaining, then higher capacity.
	 * Covers both {@code battery} and {@code battery_pack}.
	 */
	public static ItemStack findBest(net.minecraft.entity.player.PlayerInventory inv) {
		ItemStack best = ItemStack.EMPTY;
		int bestEnergy = -1;
		int bestMax = -1;
		for (int i = 0; i < inv.size(); i++) {
			ItemStack st = inv.getStack(i);
			if (!isBattery(st)) continue;
			int energy = getEnergy(st);
			int max = getMaxEnergy(st);
			if (energy > bestEnergy || (energy == bestEnergy && max > bestMax)) {
				best = st;
				bestEnergy = energy;
				bestMax = max;
			}
		}
		return best;
	}

	@Override
	public boolean isItemBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getItemBarStep(ItemStack stack) {
		int e = getEnergy(stack);
		int max = getMaxEnergy(stack);
		return Math.round(13.0f * ((float) e / (float) max));
	}

	@Override
	public int getItemBarColor(ItemStack stack) {
		float t = 1.0f - ((float) getEnergy(stack) / (float) getMaxEnergy(stack));
		t = MathHelper.clamp(t, 0.0f, 1.0f);
		int r = 255;
		int g = (int) (220 * (1.0f - t) + 40 * t);
		int b = 0;
		return (r << 16) | (g << 8) | b;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			int e = getEnergy(stack);
			int max = getMaxEnergy(stack);
			user.sendMessage(Text.translatable("message.galacticube.battery_status", e, max), true);
			user.sendMessage(Text.translatable("message.galacticube.battery_hint"), true);
		}
		return TypedActionResult.success(stack, world.isClient);
	}
}
