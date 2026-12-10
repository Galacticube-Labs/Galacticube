package ru.galacticube.content.ship;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCItems;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Schematic rocket assembly (NASA Workbench layout).
 * Slot order: nose, 6 body, fin/tank/tank/fin, fin/engine/fin.
 */
public final class ShipConstructorRecipes {
	public static final int INPUT_SLOTS = 14;

	public static final String[] SLOT_HINT_KEYS = {
			"gui.galacticube.ship_constructor.slot.nose",
			"gui.galacticube.ship_constructor.slot.body",
			"gui.galacticube.ship_constructor.slot.body",
			"gui.galacticube.ship_constructor.slot.body",
			"gui.galacticube.ship_constructor.slot.body",
			"gui.galacticube.ship_constructor.slot.body",
			"gui.galacticube.ship_constructor.slot.body",
			"gui.galacticube.ship_constructor.slot.fin",
			"gui.galacticube.ship_constructor.slot.tank",
			"gui.galacticube.ship_constructor.slot.tank",
			"gui.galacticube.ship_constructor.slot.fin",
			"gui.galacticube.ship_constructor.slot.fin",
			"gui.galacticube.ship_constructor.slot.engine",
			"gui.galacticube.ship_constructor.slot.fin",
	};

	public record Recipe(String blueprintKey, Item[] ingredients, ItemStack result) {
		public boolean matches(ItemStack[] inputs) {
			if (inputs.length < INPUT_SLOTS) return false;
			for (int i = 0; i < INPUT_SLOTS; i++) {
				ItemStack stack = inputs[i];
				Item need = ingredients[i];
				if (stack.isEmpty() || !stack.isOf(need)) return false;
			}
			return true;
		}

		public Text blueprintName() {
			return Text.translatable(blueprintKey);
		}

		public Text resultName() {
			return result.getName();
		}

		/** Unique ingredients with counts, stable order. */
		public List<Map.Entry<Item, Integer>> summary() {
			Map<Item, Integer> map = new LinkedHashMap<>();
			for (Item item : ingredients) {
				map.merge(item, 1, Integer::sum);
			}
			return new ArrayList<>(map.entrySet());
		}
	}

	private static Item[] pattern(Item nose, Item body, Item fin, Item tank, Item engine) {
		return new Item[]{
				nose,
				body, body,
				body, body,
				body, body,
				fin, tank, tank, fin,
				fin, engine, fin
		};
	}

	private static final List<Recipe> RECIPES = List.of(
			new Recipe(
					"gui.galacticube.ship_constructor.blueprint.mk1",
					pattern(GCItems.ROCKET_NOSE_CONE, GCBlocks.ROCKET_RED.asItem(), GCItems.ROCKET_FIN, GCItems.ROCKET_TANK, GCItems.ROCKET_ENGINE),
					new ItemStack(GCBlocks.LUNAR_ROCKET.asItem())
			),
			new Recipe(
					"gui.galacticube.ship_constructor.blueprint.mk2",
					pattern(GCItems.ROCKET_NOSE_CONE, GCItems.LUNAR_IRON_INGOT, GCItems.ROCKET_FIN, GCItems.ROCKET_TANK, GCItems.ROCKET_ENGINE),
					new ItemStack(GCBlocks.LUNAR_ROCKET_LEVEL_2.asItem())
			),
			new Recipe(
					"gui.galacticube.ship_constructor.blueprint.mk3",
					pattern(GCItems.ROCKET_NOSE_CONE, GCItems.MARS_IRON_INGOT, GCItems.ROCKET_FIN, GCItems.ROCKET_TANK, GCItems.ROCKET_ENGINE),
					new ItemStack(GCBlocks.LUNAR_ROCKET_LEVEL_3.asItem())
			),
			new Recipe(
					"gui.galacticube.ship_constructor.blueprint.mk4",
					pattern(GCItems.ROCKET_NOSE_CONE, GCItems.TITANIUM_INGOT, GCItems.ROCKET_FIN, GCItems.ROCKET_TANK, GCItems.URANIUM_INGOT),
					new ItemStack(GCBlocks.LUNAR_ROCKET_LEVEL_4.asItem())
			)
	);

	private ShipConstructorRecipes() {}

	public static ItemStack findResult(ItemStack[] inputs) {
		for (Recipe recipe : RECIPES) {
			if (recipe.matches(inputs)) return recipe.result().copy();
		}
		return ItemStack.EMPTY;
	}

	public static int findMatchingIndex(ItemStack[] inputs) {
		for (int i = 0; i < RECIPES.size(); i++) {
			if (RECIPES.get(i).matches(inputs)) return i;
		}
		return -1;
	}

	public static List<Recipe> all() {
		return RECIPES;
	}

	public static Recipe get(int index) {
		List<Recipe> all = RECIPES;
		if (index < 0 || index >= all.size()) return all.get(0);
		return all.get(index);
	}

	public static int count() {
		return RECIPES.size();
	}
}
