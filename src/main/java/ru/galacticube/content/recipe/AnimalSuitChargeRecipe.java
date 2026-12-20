package ru.galacticube.content.recipe;

import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;
import ru.galacticube.content.GCRecipes;
import ru.galacticube.content.items.AnimalSpaceSuitItem;
import ru.galacticube.content.items.OxygenTankItem;

/**
 * Shapeless: animal suit + oxygen tank → charged suit; empty tank returned as remainder.
 */
public class AnimalSuitChargeRecipe extends SpecialCraftingRecipe {
	public AnimalSuitChargeRecipe(Identifier id, CraftingRecipeCategory category) {
		super(id, category);
	}

	@Override
	public boolean matches(RecipeInputInventory inventory, World world) {
		ItemStack suit = ItemStack.EMPTY;
		ItemStack tank = ItemStack.EMPTY;
		int others = 0;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (stack.isEmpty()) continue;
			if (AnimalSpaceSuitItem.isAnimalSuit(stack)) {
				if (!suit.isEmpty()) return false;
				suit = stack;
			} else if (OxygenTankItem.isOxygenTank(stack)) {
				if (!tank.isEmpty()) return false;
				tank = stack;
			} else {
				others++;
			}
		}
		if (others != 0 || suit.isEmpty() || tank.isEmpty()) return false;
		if (OxygenTankItem.getOxygen(tank) <= 0) return false;
		// Only charge if suit is not already full
		return AnimalSpaceSuitItem.getOxygen(suit) < AnimalSpaceSuitItem.getMaxOxygen(suit);
	}

	@Override
	public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
		ItemStack suit = ItemStack.EMPTY;
		ItemStack tank = ItemStack.EMPTY;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (AnimalSpaceSuitItem.isAnimalSuit(stack)) suit = stack;
			else if (OxygenTankItem.isOxygenTank(stack)) tank = stack;
		}
		ItemStack out = new ItemStack(suit.getItem());
		int suitMax = AnimalSpaceSuitItem.getMaxOxygen(suit);
		int suitO = AnimalSpaceSuitItem.getOxygen(suit);
		int tankO = OxygenTankItem.getOxygen(tank);
		int need = suitMax - suitO;
		int transfer = Math.min(need, tankO);
		AnimalSpaceSuitItem.setOxygen(out, suitO + transfer);
		return out;
	}

	@Override
	public DefaultedList<ItemStack> getRemainder(RecipeInputInventory inventory) {
		DefaultedList<ItemStack> list = DefaultedList.ofSize(inventory.size(), ItemStack.EMPTY);
		ItemStack suit = ItemStack.EMPTY;
		ItemStack tank = ItemStack.EMPTY;
		int tankSlot = -1;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (AnimalSpaceSuitItem.isAnimalSuit(stack)) suit = stack;
			else if (OxygenTankItem.isOxygenTank(stack)) {
				tank = stack;
				tankSlot = i;
			}
		}
		if (tankSlot >= 0 && !tank.isEmpty() && !suit.isEmpty()) {
			int suitMax = AnimalSpaceSuitItem.getMaxOxygen(suit);
			int suitO = AnimalSpaceSuitItem.getOxygen(suit);
			int tankO = OxygenTankItem.getOxygen(tank);
			int transfer = Math.min(suitMax - suitO, tankO);
			ItemStack emptyTank = tank.copy();
			emptyTank.setCount(1);
			OxygenTankItem.setOxygen(emptyTank, tankO - transfer);
			list.set(tankSlot, emptyTank);
		}
		return list;
	}

	@Override
	public boolean fits(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return GCRecipes.ANIMAL_SUIT_CHARGE;
	}
}
