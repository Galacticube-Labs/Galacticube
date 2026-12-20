package ru.galacticube.forge;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.GCFluids;
import ru.galacticube.content.GCItemGroup;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.GCScreenHandlers;
import ru.galacticube.content.GCSounds;
import ru.galacticube.content.ProximaContent;
import ru.galacticube.worldgen.GCWorldgen;
import ru.galacticube.worldgen.structure.GCStructures;

/**
 * Phased Forge registration.
 * <p>
 * Forge's {@code LiquidBlock} requires fluids to already have a Forge registry delegate
 * before the block is constructed. So: fluids event → blocks event → items event.
 * Early events (sounds/attributes) must NOT touch {@link GCBlocks}.
 */
public final class ForgeContentBootstrap {
	private static volatile boolean fluidsCreated;
	private static volatile boolean fluidsFlushed;
	private static volatile boolean blocksCreated;
	private static volatile boolean itemsCreated;
	private static volatile boolean entitiesCreated;
	private static volatile boolean blockEntitiesCreated;
	private static volatile boolean restCreated;
	private static volatile boolean recipesCreated;

	private ForgeContentBootstrap() {}

	public static void onRegisterEvent(RegisterEvent event) {
		RegistryKey<? extends Registry<?>> key = event.getRegistryKey();

		if (isKey(key, Registries.RECIPE_SERIALIZER.getKey(), ForgeRegistries.RECIPE_SERIALIZERS.getRegistryKey())) {
			createRecipes();
			ForgeRegistryCollector.flushKey(event, Registries.RECIPE_SERIALIZER.getKey());
			return;
		}

		if (isKey(key, Registries.SOUND_EVENT.getKey(), ForgeRegistries.SOUND_EVENTS.getRegistryKey())) {
			createSounds();
			ForgeRegistryCollector.flushKey(event, Registries.SOUND_EVENT.getKey());
			return;
		}

		if (isKey(key, Registries.FLUID.getKey(), ForgeRegistries.FLUIDS.getRegistryKey())) {
			createFluids();
			ForgeRegistryCollector.flushKey(event, Registries.FLUID.getKey());
			fluidsFlushed = true;
			GalacticubeMod.LOGGER.info("Forge: fluids registered");
			return;
		}

		if (isKey(key, Registries.BLOCK.getKey(), ForgeRegistries.BLOCKS.getRegistryKey())) {
			requireFluidsFlushed();
			createBlocks();
			ForgeRegistryCollector.flushKey(event, Registries.BLOCK.getKey());
			GalacticubeMod.LOGGER.info("Forge: blocks registered");
			return;
		}

		if (isKey(key, Registries.ITEM.getKey(), ForgeRegistries.ITEMS.getRegistryKey())) {
			requireFluidsFlushed();
			createBlocks();
			createItems();
			ForgeRegistryCollector.flushKey(event, Registries.ITEM.getKey());
			GalacticubeMod.LOGGER.info("Forge: items registered");
			return;
		}

		if (isKey(key, Registries.ENTITY_TYPE.getKey(), ForgeRegistries.ENTITY_TYPES.getRegistryKey())) {
			createEntities();
			ForgeRegistryCollector.flushKey(event, Registries.ENTITY_TYPE.getKey());
			return;
		}

		if (isKey(key, Registries.BLOCK_ENTITY_TYPE.getKey(), ForgeRegistries.BLOCK_ENTITY_TYPES.getRegistryKey())) {
			requireFluidsFlushed();
			createBlocks();
			createBlockEntities();
			ForgeRegistryCollector.flushKey(event, Registries.BLOCK_ENTITY_TYPE.getKey());
			return;
		}

		// Remaining registries (menus, features, structure types, creative tabs, …)
		if (fluidsFlushed) {
			createRest();
		}
		ForgeRegistryCollector.flushKey(event, key);
	}

	@SafeVarargs
	private static boolean isKey(RegistryKey<? extends Registry<?>> key, RegistryKey<? extends Registry<?>>... options) {
		for (RegistryKey<? extends Registry<?>> o : options) {
			if (key.equals(o)) return true;
		}
		return false;
	}

	private static void requireFluidsFlushed() {
		if (!fluidsFlushed) {
			throw new IllegalStateException(
					"Forge registered blocks/items before fluids. Fluids must be registered first for LiquidBlock.");
		}
	}

	private static void createSounds() {
		ForgeRegistryBootstrap.unfreezeForConstruction();
		GCSounds.register();
	}

	private static void createFluids() {
		if (fluidsCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (fluidsCreated) return;
			GalacticubeMod.LOGGER.info("Forge phase: create fluids");
			ForgeRegistryBootstrap.unfreezeForConstruction();
			GCFluids.register();
			fluidsCreated = true;
		}
	}

	private static void createBlocks() {
		if (blocksCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (blocksCreated) return;
			GalacticubeMod.LOGGER.info("Forge phase: create blocks");
			ForgeRegistryBootstrap.unfreezeForConstruction();
			GCSounds.register();
			GCBlocks.register();
			ProximaContent.register();
			blocksCreated = true;
		}
	}

	private static void createItems() {
		if (itemsCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (itemsCreated) return;
			GalacticubeMod.LOGGER.info("Forge phase: create items");
			ForgeRegistryBootstrap.unfreezeForConstruction();
			GCItems.register();
			itemsCreated = true;
		}
	}

	private static void createEntities() {
		if (entitiesCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (entitiesCreated) return;
			GalacticubeMod.LOGGER.info("Forge phase: create entities");
			ForgeRegistryBootstrap.unfreezeForConstruction();
			GCEntities.register();
			entitiesCreated = true;
		}
	}

	private static void createBlockEntities() {
		if (blockEntitiesCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (blockEntitiesCreated) return;
			GCBlockEntities.register();
			blockEntitiesCreated = true;
		}
	}

	private static void createRest() {
		if (restCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (restCreated) return;
			GalacticubeMod.LOGGER.info("Forge phase: remaining content");
			ForgeRegistryBootstrap.unfreezeForConstruction();
			createBlocks();
			createItems();
			createEntities();
			createBlockEntities();
			GCItemGroup.register();
			GCScreenHandlers.register();
			GCDimensions.register();
			GCWorldgen.register();
			GCStructures.register();
			restCreated = true;
		}
	}

	private static void createRecipes() {
		if (recipesCreated) return;
		synchronized (ForgeContentBootstrap.class) {
			if (recipesCreated) return;
			GalacticubeMod.LOGGER.info("Forge phase: recipe serializers");
			var serializer = ru.galacticube.content.GCRecipes.createSerializer();
			ForgeRegistryCollector.register(
					Registries.RECIPE_SERIALIZER,
					GalacticubeMod.id("animal_suit_charge"),
					serializer
			);
			recipesCreated = true;
		}
	}

	public static void ensureRegistered() {
		if (!fluidsFlushed) {
			GalacticubeMod.LOGGER.warn("ensureRegistered() before fluids flushed — waiting for RegisterEvent order");
			return;
		}
		createRest();
	}
}
