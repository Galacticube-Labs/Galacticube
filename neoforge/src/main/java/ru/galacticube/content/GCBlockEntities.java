package ru.galacticube.content;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.blocks.PlanetGlobeBlockEntity;
import ru.galacticube.content.energy.ChargerBlockEntity;
import ru.galacticube.content.energy.CoalGeneratorBlockEntity;
import ru.galacticube.content.energy.SolarPanelBlockEntity;
import ru.galacticube.content.oil.OilRefineryBlockEntity;
import ru.galacticube.content.oxygen.OxygenDistributorBlockEntity;
import ru.galacticube.content.oxygen.OxygenDomeBlockEntity;
import ru.galacticube.content.rocket.LunarRocketBlockEntity;
import ru.galacticube.content.ship.ShipConstructorBlockEntity;
import ru.galacticube.forge.ForgeRegistryCollector;

public final class GCBlockEntities {
	private GCBlockEntities() {}

	public static BlockEntityType<LunarRocketBlockEntity> LUNAR_ROCKET;
	public static BlockEntityType<ShipConstructorBlockEntity> SHIP_CONSTRUCTOR;
	public static BlockEntityType<OilRefineryBlockEntity> OIL_REFINERY;
	public static BlockEntityType<CoalGeneratorBlockEntity> COAL_GENERATOR;
	public static BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL;
	public static BlockEntityType<ChargerBlockEntity> CHARGER;
	public static BlockEntityType<OxygenDistributorBlockEntity> OXYGEN_DISTRIBUTOR;
	public static BlockEntityType<OxygenDomeBlockEntity> OXYGEN_DOME;
	public static BlockEntityType<PlanetGlobeBlockEntity> PLANET_GLOBE;

	public static void register() {
		LUNAR_ROCKET = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("lunar_rocket"),
				BlockEntityType.Builder.create(LunarRocketBlockEntity::new,
						GCBlocks.LUNAR_ROCKET,
						GCBlocks.LUNAR_ROCKET_LEVEL_2,
						GCBlocks.LUNAR_ROCKET_LEVEL_3,
						GCBlocks.LUNAR_ROCKET_LEVEL_4,
						GCBlocks.CLASSIC_LUNAR_ROCKET).build(null)
		);

		SHIP_CONSTRUCTOR = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("ship_constructor"),
				BlockEntityType.Builder.create(ShipConstructorBlockEntity::new, GCBlocks.SHIP_CONSTRUCTOR).build(null)
		);

		OIL_REFINERY = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("oil_refinery"),
				BlockEntityType.Builder.create(OilRefineryBlockEntity::new, GCBlocks.OIL_REFINERY).build(null)
		);

		COAL_GENERATOR = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("coal_generator"),
				BlockEntityType.Builder.create(CoalGeneratorBlockEntity::new, GCBlocks.COAL_GENERATOR).build(null)
		);

		SOLAR_PANEL = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("solar_panel"),
				BlockEntityType.Builder.create(SolarPanelBlockEntity::new, GCBlocks.SOLAR_PANEL).build(null)
		);

		CHARGER = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("charger"),
				BlockEntityType.Builder.create(ChargerBlockEntity::new, GCBlocks.CHARGER).build(null)
		);

		OXYGEN_DISTRIBUTOR = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("oxygen_distributor"),
				BlockEntityType.Builder.create(OxygenDistributorBlockEntity::new, GCBlocks.OXYGEN_DISTRIBUTOR).build(null)
		);

		OXYGEN_DOME = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("oxygen_dome"),
				BlockEntityType.Builder.create(OxygenDomeBlockEntity::new, GCBlocks.OXYGEN_DOME).build(null)
		);

		PLANET_GLOBE = ForgeRegistryCollector.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("planet_globe"),
				BlockEntityType.Builder.create(PlanetGlobeBlockEntity::new, GCBlocks.ALL_GLOBES).build(null)
		);
	}
}
