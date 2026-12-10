package ru.galacticube.gameplay.suit;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCItems;

/**
 * Specialized EVA suits. Full set (helmet+chest+legs+boots) required for protection.
 */
public enum SuitType {
	/** Cosmic / basic — vacuum + oxygen life support. */
	COSMIC,
	/** Mercury / hot worlds. */
	THERMAL,
	/** Venus / acid environments. */
	ACID,
	/** Pluto / cryogenic cold. */
	CRYO,
	/** Jetpack flight + vacuum. */
	FLIGHT;

	public boolean protectsVacuum() {
		return true; // all five suits are sealed EVA suits
	}

	public boolean protectsHeat() {
		return this == THERMAL;
	}

	public boolean protectsAcid() {
		return this == ACID;
	}

	public boolean protectsExtremeCold() {
		return this == CRYO;
	}

	public boolean canFly() {
		return this == FLIGHT;
	}

	/** Mild night cold (Mars) — any sealed suit is enough. */
	public boolean protectsMildCold() {
		return true;
	}

	@Nullable
	public static SuitType wornFullSet(PlayerEntity player) {
		Item helmet = player.getEquippedStack(EquipmentSlot.HEAD).getItem();
		Item chest = player.getEquippedStack(EquipmentSlot.CHEST).getItem();
		Item legs = player.getEquippedStack(EquipmentSlot.LEGS).getItem();
		Item boots = player.getEquippedStack(EquipmentSlot.FEET).getItem();
		for (SuitType t : values()) {
			if (isPiece(t, EquipmentSlot.HEAD, helmet)
					&& isPiece(t, EquipmentSlot.CHEST, chest)
					&& isPiece(t, EquipmentSlot.LEGS, legs)
					&& isPiece(t, EquipmentSlot.FEET, boots)) {
				return t;
			}
		}
		return null;
	}

	public static boolean isAnySuitPiece(ItemStack stack) {
		if (stack.isEmpty()) return false;
		Item i = stack.getItem();
		return i == GCItems.SPACE_HELMET || i == GCItems.SPACE_PLATE || i == GCItems.SPACE_LEGS || i == GCItems.SPACE_BOOTS
				|| i == GCItems.THERMAL_HELMET || i == GCItems.THERMAL_CHESTPLATE || i == GCItems.THERMAL_LEGGINGS || i == GCItems.THERMAL_BOOTS
				|| i == GCItems.ACID_HELMET || i == GCItems.ACID_CHESTPLATE || i == GCItems.ACID_LEGGINGS || i == GCItems.ACID_BOOTS
				|| i == GCItems.CRYO_HELMET || i == GCItems.CRYO_CHESTPLATE || i == GCItems.CRYO_LEGGINGS || i == GCItems.CRYO_BOOTS
				|| i == GCItems.FLIGHT_HELMET || i == GCItems.FLIGHT_CHESTPLATE || i == GCItems.FLIGHT_LEGGINGS || i == GCItems.FLIGHT_BOOTS;
	}

	private static boolean isPiece(SuitType type, EquipmentSlot slot, Item item) {
		return switch (type) {
			case COSMIC -> switch (slot) {
				case HEAD -> item == GCItems.SPACE_HELMET;
				case CHEST -> item == GCItems.SPACE_PLATE;
				case LEGS -> item == GCItems.SPACE_LEGS;
				case FEET -> item == GCItems.SPACE_BOOTS;
				default -> false;
			};
			case THERMAL -> switch (slot) {
				case HEAD -> item == GCItems.THERMAL_HELMET;
				case CHEST -> item == GCItems.THERMAL_CHESTPLATE;
				case LEGS -> item == GCItems.THERMAL_LEGGINGS;
				case FEET -> item == GCItems.THERMAL_BOOTS;
				default -> false;
			};
			case ACID -> switch (slot) {
				case HEAD -> item == GCItems.ACID_HELMET;
				case CHEST -> item == GCItems.ACID_CHESTPLATE;
				case LEGS -> item == GCItems.ACID_LEGGINGS;
				case FEET -> item == GCItems.ACID_BOOTS;
				default -> false;
			};
			case CRYO -> switch (slot) {
				case HEAD -> item == GCItems.CRYO_HELMET;
				case CHEST -> item == GCItems.CRYO_CHESTPLATE;
				case LEGS -> item == GCItems.CRYO_LEGGINGS;
				case FEET -> item == GCItems.CRYO_BOOTS;
				default -> false;
			};
			case FLIGHT -> switch (slot) {
				case HEAD -> item == GCItems.FLIGHT_HELMET;
				case CHEST -> item == GCItems.FLIGHT_CHESTPLATE;
				case LEGS -> item == GCItems.FLIGHT_LEGGINGS;
				case FEET -> item == GCItems.FLIGHT_BOOTS;
				default -> false;
			};
		};
	}
}
