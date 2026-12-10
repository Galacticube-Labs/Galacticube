package ru.galacticube.content;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.oil.OilRefineryScreenHandler;
import ru.galacticube.content.rocket.DestinationScreenHandler;
import ru.galacticube.content.rocket.LunarRocketScreenHandler;
import ru.galacticube.content.rocket.RocketFuelScreenHandler;
import ru.galacticube.content.ship.ShipConstructorScreenHandler;
import ru.galacticube.content.energy.CoalGeneratorScreenHandler;
import ru.galacticube.content.energy.ChargerScreenHandler;
import ru.galacticube.content.energy.SolarPanelScreenHandler;
import ru.galacticube.content.oxygen.OxygenDistributorScreenHandler;
import ru.galacticube.content.oxygen.OxygenDomeScreenHandler;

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
		LUNAR_ROCKET = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("lunar_rocket"),
				new ExtendedScreenHandlerType<>(LunarRocketScreenHandler::new)
		);
		DESTINATION_SELECT = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("destination_select"),
				new ExtendedScreenHandlerType<>(DestinationScreenHandler::new)
		);
		SHIP_CONSTRUCTOR = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("ship_constructor"),
				new ExtendedScreenHandlerType<>(ShipConstructorScreenHandler::new)
		);
		OIL_REFINERY = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("oil_refinery"),
				new ExtendedScreenHandlerType<>(OilRefineryScreenHandler::new)
		);
		ROCKET_FUEL = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("rocket_fuel"),
				new ExtendedScreenHandlerType<>(RocketFuelScreenHandler::new)
		);
		COAL_GENERATOR = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("coal_generator"),
				new ExtendedScreenHandlerType<>(CoalGeneratorScreenHandler::new)
		);
		CHARGER = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("charger"),
				new ExtendedScreenHandlerType<>(ChargerScreenHandler::new)
		);
		SOLAR_PANEL = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("solar_panel"),
				new ExtendedScreenHandlerType<>(SolarPanelScreenHandler::new)
		);
		OXYGEN_DISTRIBUTOR = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("oxygen_distributor"),
				new ExtendedScreenHandlerType<>(OxygenDistributorScreenHandler::new)
		);
		OXYGEN_DOME = Registry.register(
				Registries.SCREEN_HANDLER,
				GalacticubeMod.id("oxygen_dome"),
				new ExtendedScreenHandlerType<>(OxygenDomeScreenHandler::new)
		);
	}
}
