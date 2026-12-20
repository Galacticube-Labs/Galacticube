package ru.galacticube.content;

import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.recipe.AnimalSuitChargeRecipe;

public final class GCRecipes {
	private GCRecipes() {}

	public static RecipeSerializer<AnimalSuitChargeRecipe> ANIMAL_SUIT_CHARGE;

	/** Fabric: register directly into the vanilla registry. */
	public static void register() {
		if (ANIMAL_SUIT_CHARGE != null) return;
		ANIMAL_SUIT_CHARGE = Registry.register(
				Registries.RECIPE_SERIALIZER,
				GalacticubeMod.id("animal_suit_charge"),
				createSerializer()
		);
	}

	/**
	 * Forge/NeoForge: build the serializer only; registration goes through
	 * {@code ForgeRegistryCollector} during the RECIPE_SERIALIZER RegisterEvent.
	 */
	public static RecipeSerializer<AnimalSuitChargeRecipe> createSerializer() {
		if (ANIMAL_SUIT_CHARGE == null) {
			ANIMAL_SUIT_CHARGE = new SpecialRecipeSerializer<>(AnimalSuitChargeRecipe::new);
		}
		return ANIMAL_SUIT_CHARGE;
	}
}
