package ru.galacticube.content;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.ItemTags;

public class GCToolMaterials {
	public static final ToolMaterial LUNAR_IRON = new ToolMaterial() {
		@Override
		public int getDurability() {
			return 500; // Between Iron (250) and Diamond (1561)
		}

		@Override
		public float getMiningSpeedMultiplier() {
			return 7.0f; // Between Iron (6.0) and Diamond (8.0)
		}

		@Override
		public float getAttackDamage() {
			return 2.5f; // Between Iron (2.0) and Diamond (3.0)
		}

		@Override
		public int getMiningLevel() {
			return 2; // Same as Iron
		}

		@Override
		public int getEnchantability() {
			return 18; // Between Iron (14) and Diamond (10)
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.ofItems(GCItems.LUNAR_IRON_INGOT);
		}
	};
	
	public static final ToolMaterial MARS_IRON = new ToolMaterial() {
		@Override
		public int getDurability() {
			return 550; // Slightly more than Lunar Iron
		}

		@Override
		public float getMiningSpeedMultiplier() {
			return 7.5f; // Slightly faster than Lunar Iron
		}

		@Override
		public float getAttackDamage() {
			return 2.7f; // Slightly more damage than Lunar Iron
		}

		@Override
		public int getMiningLevel() {
			return 2; // Same as Iron and Lunar Iron
		}

		@Override
		public int getEnchantability() {
			return 16; // Between Iron (14) and Diamond (10)
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.ofItems(GCItems.MARS_IRON_INGOT);
		}
	};

	public static final ToolMaterial TITANIUM = new ToolMaterial() {
		@Override
		public int getDurability() {
			return 1650; // slightly above Diamond
		}

		@Override
		public float getMiningSpeedMultiplier() {
			return 9.0f;
		}

		@Override
		public float getAttackDamage() {
			return 3.0f;
		}

		@Override
		public int getMiningLevel() {
			return 3; // diamond level
		}

		@Override
		public int getEnchantability() {
			return 12;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.ofItems(GCItems.TITANIUM_INGOT);
		}
	};

	public static final ToolMaterial NICKEL = new ToolMaterial() {
		@Override
		public int getDurability() {
			return 900;
		}

		@Override
		public float getMiningSpeedMultiplier() {
			return 7.8f;
		}

		@Override
		public float getAttackDamage() {
			return 2.6f;
		}

		@Override
		public int getMiningLevel() {
			return 2; // iron level
		}

		@Override
		public int getEnchantability() {
			return 18;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.ofItems(GCItems.NICKEL_INGOT);
		}
	};

	public static final ToolMaterial URANIUM = new ToolMaterial() {
		@Override
		public int getDurability() {
			return 1200;
		}

		@Override
		public float getMiningSpeedMultiplier() {
			return 8.2f;
		}

		@Override
		public float getAttackDamage() {
			return 3.2f; // heavier hit
		}

		@Override
		public int getMiningLevel() {
			return 3;
		}

		@Override
		public int getEnchantability() {
			return 10;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.ofItems(GCItems.URANIUM_INGOT);
		}
	};
}

