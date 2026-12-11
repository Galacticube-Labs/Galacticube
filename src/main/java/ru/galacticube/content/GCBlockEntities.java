package ru.galacticube.content;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.oil.OilRefineryBlockEntity;
import ru.galacticube.content.rocket.LunarRocketBlockEntity;
import ru.galacticube.content.ship.ShipConstructorBlockEntity;
import ru.galacticube.content.energy.CoalGeneratorBlockEntity;
import ru.galacticube.content.energy.SolarPanelBlockEntity;
import ru.galacticube.content.energy.ChargerBlockEntity;
import ru.galacticube.content.oxygen.OxygenDistributorBlockEntity;
import ru.galacticube.content.oxygen.OxygenDomeBlockEntity;
import ru.galacticube.content.blocks.PlanetGlobeBlockEntity;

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
		LUNAR_ROCKET = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("lunar_rocket"),
				FabricBlockEntityTypeBuilder.create(LunarRocketBlockEntity::new,
					GCBlocks.LUNAR_ROCKET,
					GCBlocks.LUNAR_ROCKET_LEVEL_2,
					GCBlocks.LUNAR_ROCKET_LEVEL_3,
					GCBlocks.LUNAR_ROCKET_LEVEL_4,
					GCBlocks.CLASSIC_LUNAR_ROCKET).build()
		);

		SHIP_CONSTRUCTOR = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("ship_constructor"),
				FabricBlockEntityTypeBuilder.create(ShipConstructorBlockEntity::new, GCBlocks.SHIP_CONSTRUCTOR).build()
		);

		OIL_REFINERY = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("oil_refinery"),
				FabricBlockEntityTypeBuilder.create(OilRefineryBlockEntity::new,
						GCBlocks.OIL_REFINERY, GCBlocks.TITAN_METHANE_REFINERY).build()
		);

		COAL_GENERATOR = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("coal_generator"),
				FabricBlockEntityTypeBuilder.create(CoalGeneratorBlockEntity::new, GCBlocks.COAL_GENERATOR).build()
		);

		SOLAR_PANEL = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("solar_panel"),
				FabricBlockEntityTypeBuilder.create(SolarPanelBlockEntity::new, GCBlocks.SOLAR_PANEL).build()
		);

		CHARGER = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("charger"),
				FabricBlockEntityTypeBuilder.create(ChargerBlockEntity::new, GCBlocks.CHARGER).build()
		);

		OXYGEN_DISTRIBUTOR = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("oxygen_distributor"),
				FabricBlockEntityTypeBuilder.create(OxygenDistributorBlockEntity::new, GCBlocks.OXYGEN_DISTRIBUTOR).build()
		);

		OXYGEN_DOME = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("oxygen_dome"),
				FabricBlockEntityTypeBuilder.create(OxygenDomeBlockEntity::new, GCBlocks.OXYGEN_DOME).build()
		);

		PLANET_GLOBE = Registry.register(
				Registries.BLOCK_ENTITY_TYPE,
				GalacticubeMod.id("planet_globe"),
				FabricBlockEntityTypeBuilder.create(PlanetGlobeBlockEntity::new, GCBlocks.ALL_GLOBES).build()
		);
	}
}
