package ru.galacticube.content.items;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import ru.galacticube.gameplay.AnimalSuits;

/**
 * Craft empty (black bar) → charge next to an oxygen tank (green bar) → right-click animal.
 */
public class AnimalSpaceSuitItem extends Item {
	public static final String NBT_OXYGEN = "oxygen";
	public static final String NBT_MAX_OXYGEN = "max_oxygen";
	public static final int DEFAULT_MAX_OXYGEN_SECONDS = 300;

	public AnimalSpaceSuitItem(Settings settings) {
		super(settings.maxCount(1));
	}

	public static int getMaxOxygen(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		if (nbt != null && nbt.contains(NBT_MAX_OXYGEN)) {
			return Math.max(1, nbt.getInt(NBT_MAX_OXYGEN));
		}
		return DEFAULT_MAX_OXYGEN_SECONDS;
	}

	/** Crafted empty by default (unlike player oxygen tanks). */
	public static int getOxygen(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		int max = getMaxOxygen(stack);
		if (nbt == null || !nbt.contains(NBT_OXYGEN)) {
			return 0;
		}
		return MathHelper.clamp(nbt.getInt(NBT_OXYGEN), 0, max);
	}

	public static void setOxygen(ItemStack stack, int oxygenSeconds) {
		int max = getMaxOxygen(stack);
		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.putInt(NBT_OXYGEN, MathHelper.clamp(oxygenSeconds, 0, max));
		nbt.putInt(NBT_MAX_OXYGEN, max);
	}

	/** Full tank — for creative inventory. */
	public static ItemStack createChargedStack(Item item) {
		ItemStack stack = new ItemStack(item);
		setOxygen(stack, DEFAULT_MAX_OXYGEN_SECONDS);
		return stack;
	}

	public static boolean isAnimalSuit(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof AnimalSpaceSuitItem;
	}

	public static boolean isCharged(ItemStack stack) {
		return isAnimalSuit(stack) && getOxygen(stack) > 0;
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
		// Empty = black strip; charged = green
		return getOxygen(stack) <= 0 ? 0x101010 : 0x33CC44;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			int o = getOxygen(stack);
			int max = getMaxOxygen(stack);
			user.sendMessage(Text.translatable("message.galacticube.animal_suit_status", o, max), true);
			if (o <= 0) {
				user.sendMessage(Text.translatable("message.galacticube.animal_suit_empty_hint"), true);
			} else {
				user.sendMessage(Text.translatable("message.galacticube.animal_suit_use_hint"), true);
			}
		}
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
		if (!(entity instanceof AnimalEntity animal)) {
			if (!user.getWorld().isClient) {
				user.sendMessage(Text.translatable("message.galacticube.animal_suit_not_animal"), true);
			}
			return ActionResult.FAIL;
		}
		if (!isCharged(stack)) {
			if (!user.getWorld().isClient) {
				user.sendMessage(Text.translatable("message.galacticube.animal_suit_need_charge"), true);
			}
			return ActionResult.FAIL;
		}
		if (AnimalSuits.hasSuit(animal)) {
			if (!user.getWorld().isClient) {
				user.sendMessage(Text.translatable("message.galacticube.animal_suit_already"), true);
			}
			return ActionResult.FAIL;
		}

		if (!user.getWorld().isClient) {
			int oxygen = getOxygen(stack);
			AnimalSuits.equip(animal, oxygen, getMaxOxygen(stack));
			if (!user.getAbilities().creativeMode) {
				stack.decrement(1);
			}
			user.sendMessage(Text.translatable("message.galacticube.animal_suit_equipped", animal.getName()), true);
		}
		return ActionResult.success(user.getWorld().isClient());
	}
}
