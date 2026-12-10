package ru.galacticube.content;

import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.energy.ChargerScreenHandler;
import ru.galacticube.content.energy.CoalGeneratorScreenHandler;
import ru.galacticube.content.energy.SolarPanelScreenHandler;
import ru.galacticube.content.oil.OilRefineryScreenHandler;
import ru.galacticube.content.oxygen.OxygenDistributorScreenHandler;
import ru.galacticube.content.oxygen.OxygenDomeScreenHandler;
import ru.galacticube.content.rocket.DestinationScreenHandler;
import ru.galacticube.content.rocket.LunarRocketScreenHandler;
import ru.galacticube.content.rocket.RocketFuelScreenHandler;
import ru.galacticube.content.ship.ShipConstructorScreenHandler;
import ru.galacticube.forge.ForgeRegistryCollector;

public final class GCScreenHandlers {
	private GCScreenHandlers() {}

	public static ScreenHandlerType<LunarRocketScreenHandler> LUNAR_ROCKET;
	public static ScreenHandlerType<DestinationScreenHandler> DESTINATION_SELECT;
	public static ScreenHandlerType<ShipConstructorScreenHandler> SHIP_CONSTRUCTOR;
	public static ScreenHandlerType<OilRefineryScreenHandler> OIL_REFINERY;
	public static ScreenHandlerType<RocketFuelScreenHandler> ROCKET_FUEL;
	public static ScreenHandlerType<CoalGeneratorScreenHandler> COAL_GENERATOR;
	public static ScreenHandlerType<ChargerScreenHandler> CHARGER;
	public static ScreenHandlerType<SolarPanelScreenHandler> SOLAR_PANEL;
	public static ScreenHandlerType<OxygenDistributorScreenHandler> OXYGEN_DISTRIBUTOR;
	public static ScreenHandlerType<OxygenDomeScreenHandler> OXYGEN_DOME;

	public static void register() {
		LUNAR_ROCKET = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("lunar_rocket"),
				IForgeMenuType.create(LunarRocketScreenHandler::new)
		);
		DESTINATION_SELECT = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("destination_select"),
				IForgeMenuType.create(DestinationScreenHandler::new)
		);
		SHIP_CONSTRUCTOR = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("ship_constructor"),
				IForgeMenuType.create(ShipConstructorScreenHandler::new)
		);
		OIL_REFINERY = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("oil_refinery"),
				IForgeMenuType.create(OilRefineryScreenHandler::new)
		);
		ROCKET_FUEL = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("rocket_fuel"),
				IForgeMenuType.create(RocketFuelScreenHandler::new)
		);
		COAL_GENERATOR = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("coal_generator"),
				IForgeMenuType.create(CoalGeneratorScreenHandler::new)
		);
		CHARGER = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("charger"),
				IForgeMenuType.create(ChargerScreenHandler::new)
		);
		SOLAR_PANEL = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("solar_panel"),
				IForgeMenuType.create(SolarPanelScreenHandler::new)
		);
		OXYGEN_DISTRIBUTOR = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("oxygen_distributor"),
				IForgeMenuType.create(OxygenDistributorScreenHandler::new)
		);
		OXYGEN_DOME = ForgeRegistryCollector.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("oxygen_dome"),
				IForgeMenuType.create(OxygenDomeScreenHandler::new)
		);
	}
}
