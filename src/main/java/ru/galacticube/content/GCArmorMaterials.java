package ru.galacticube.content;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;

import java.util.EnumMap;
import java.util.function.Supplier;

public final class GCArmorMaterials {
	private GCArmorMaterials() {}

	private static EnumMap<ArmorItem.Type, Integer> prot(int boots, int legs, int chest, int helm) {
		return Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
			m.put(ArmorItem.Type.BOOTS, boots);
			m.put(ArmorItem.Type.LEGGINGS, legs);
			m.put(ArmorItem.Type.CHESTPLATE, chest);
			m.put(ArmorItem.Type.HELMET, helm);
		});
	}

	private static ArmorMaterial suit(String textureName, EnumMap<ArmorItem.Type, Integer> protection,
									  int durabilityMul, int enchant, float toughness, float knockback,
									  Supplier<Ingredient> repair) {
		return new ArmorMaterial() {
			@Override public int getDurability(ArmorItem.Type type) { return protection.get(type) * durabilityMul; }
			@Override public int getProtection(ArmorItem.Type type) { return protection.get(type); }
			@Override public int getEnchantability() { return enchant; }
			@Override public SoundEvent getEquipSound() { return SoundEvents.ITEM_ARMOR_EQUIP_IRON; }
			@Override public Ingredient getRepairIngredient() { return repair.get(); }
			@Override public String getName() { return "galacticube:" + textureName; }
			@Override public float getToughness() { return toughness; }
			@Override public float getKnockbackResistance() { return knockback; }
		};
	}

	/** Cosmic / basic EVA. */
	public static final ArmorMaterial SPACE_SUIT = suit("space", prot(2, 5, 6, 2), 18, 15, 2.0f, 0.0f,
			() -> Ingredient.ofItems(Items.IRON_INGOT));

	/** Thermal — Mercury / hot worlds. */
	public static final ArmorMaterial THERMAL_SUIT = suit("thermal", prot(3, 6, 7, 3), 24, 12, 2.5f, 0.05f,
			() -> Ingredient.ofItems(GCItems.TITANIUM_INGOT));

	/** Acid — Venus. */
	public static final ArmorMaterial ACID_SUIT = suit("acid", prot(2, 5, 6, 2), 22, 14, 2.0f, 0.0f,
			() -> Ingredient.ofItems(GCItems.NICKEL_INGOT));

	/** Cryogenic — Pluto / extreme cold. */
	public static final ArmorMaterial CRYO_SUIT = suit("cryo", prot(3, 6, 7, 3), 24, 10, 2.2f, 0.02f,
			() -> Ingredient.ofItems(GCItems.URANIUM_INGOT));

	/** Flight / jetpack. */
	public static final ArmorMaterial FLIGHT_SUIT = suit("flight", prot(2, 5, 6, 2), 20, 16, 2.0f, 0.0f,
			() -> Ingredient.ofItems(GCItems.LUNAR_IRON_INGOT));
}
