package ru.galacticube.valpha;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.World;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.PlanetEnvironment;
import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.api.registry.model.StarType;

/**
 * Registers Valpha solar system + planet Astra for the rocket map / teleport API.
 */
public final class ValphaAddon implements GalacticubeAddon {
	public static final RegistryKey<World> ASTRA_WORLD =
			RegistryKey.of(RegistryKeys.WORLD, ValphaMod.id("astra"));

	@Override
	public void onInitialize(GalacticubeApi api) {
		var valpha = new SolarSystem(
				ValphaMod.id("valpha"),
				StarType.G,
				0xFFB8E0FF,
				0.9f,
				1.1f
		)
				.withSortOrder(100)
				.withDisplayKeys(
						"gui.galacticube.system.valpha",
						"gui.galacticube.system.valpha_short",
						"gui.galacticube.system.valpha_header"
				);
		api.galaxy().registerSystem(valpha);

		var astraId = ValphaMod.id("astra");
		api.galaxy().registerObject(new GalaxyObject(
				astraId,
				valpha.id(),
				GalaxyObjectType.PLANET,
				"gui.galacticube_valpha.destination.astra",
				"galacticube:textures/gui/planet_earth.png",
				1,
				18f,
				true,
				null
		));

		api.destinations().register(Destination.of(astraId, ASTRA_WORLD, 4, true)
				.withGravity(1.0)
				.withEnvironment(PlanetEnvironment.none()));

		ValphaMod.LOGGER.info("Registered Valpha + Astra (API {}).", GalacticubeApi.API_VERSION);
	}
}
