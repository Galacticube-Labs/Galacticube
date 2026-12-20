package ru.galacticube.gameplay;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.items.AnimalSpaceSuitItem;

/**
 * Server + client helpers for animals wearing a charged animal space suit.
 */
public final class AnimalSuits {
	private AnimalSuits() {}

	public static boolean hasSuit(LivingEntity entity) {
		if (entity instanceof AnimalSuitAccess access) {
			return access.galacticube$hasAnimalSuit();
		}
		return false;
	}

	public static int getOxygen(LivingEntity entity) {
		if (entity instanceof AnimalSuitAccess access) {
			return access.galacticube$getAnimalSuitOxygen();
		}
		return 0;
	}

	public static boolean hasActiveSuit(LivingEntity entity) {
		return hasSuit(entity) && getOxygen(entity) > 0;
	}

	public static void equip(AnimalEntity animal, int oxygen, int maxOxygen) {
		if (!(animal instanceof AnimalSuitAccess access)) return;
		int max = Math.max(1, maxOxygen);
		int o = MathHelper.clamp(oxygen, 0, max);
		access.galacticube$setAnimalSuit(true, o, max);
	}

	public static void clear(LivingEntity entity, boolean dropEmptySuit) {
		if (!(entity instanceof AnimalSuitAccess access)) return;
		boolean had = access.galacticube$hasAnimalSuit();
		access.galacticube$setAnimalSuit(false, 0, AnimalSpaceSuitItem.DEFAULT_MAX_OXYGEN_SECONDS);
		if (had && dropEmptySuit && !entity.getWorld().isClient) {
			ItemStack empty = new ItemStack(GCItems.ANIMAL_SPACE_SUIT);
			AnimalSpaceSuitItem.setOxygen(empty, 0);
			ItemEntity drop = new ItemEntity(entity.getWorld(), entity.getX(), entity.getY() + 0.5, entity.getZ(), empty);
			entity.getWorld().spawnEntity(drop);
		}
	}

	/** Drain 1s of oxygen; returns true if still protected. */
	public static boolean tickOxygenOrExpire(LivingEntity entity) {
		if (!(entity instanceof AnimalSuitAccess access)) return false;
		if (!access.galacticube$hasAnimalSuit()) return false;
		int o = access.galacticube$getAnimalSuitOxygen();
		if (o <= 0) {
			clear(entity, true);
			return false;
		}
		access.galacticube$setAnimalSuitOxygen(o - 1);
		if (access.galacticube$getAnimalSuitOxygen() <= 0) {
			clear(entity, true);
			return false;
		}
		return true;
	}
}
