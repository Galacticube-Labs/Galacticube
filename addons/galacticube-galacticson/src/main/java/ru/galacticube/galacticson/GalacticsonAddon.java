package ru.galacticube.galacticson;

import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.*;
import ru.galacticube.galacticson.content.GalacticsonDimensions;

public final class GalacticsonAddon implements GalacticubeAddon {
	@Override
	public void onInitialize(GalacticubeApi api) {
		var son = new SolarSystem(GalacticsonMod.id("son"), StarType.G, 0xFFFFE066, 1.15f, 1.2f)
				.withSortOrder(50)
				.withDisplayKeys("gui.galacticube.system.son", "gui.galacticube.system.son_short", "gui.galacticube.system.son_header");
		api.galaxy().registerSystem(son);

		var alpha = new SolarSystem(GalacticsonMod.id("alpha_son"), StarType.A, 0xFFA8D8FF, 1.4f, 1.6f)
				.withSortOrder(51)
				.withDisplayKeys("gui.galacticube.system.alpha_son", "gui.galacticube.system.alpha_son_short", "gui.galacticube.system.alpha_son_header");
		api.galaxy().registerSystem(alpha);

		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("valaris"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.valaris", "galacticube_galacticson:textures/gui/planet_valaris.png", 1, 18.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("valaris"), GalacticsonDimensions.VALARIS_WORLD, 4, false).withGravity(1.3).withEnvironment(PlanetEnvironment.none().withExtremeHeat(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("serlis"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.serlis", "galacticube_galacticson:textures/gui/planet_serlis.png", 2, 17.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("serlis"), GalacticsonDimensions.SERLIS_WORLD, 4, false).withGravity(1.1).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("ferna"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.ferna", "galacticube_galacticson:textures/gui/planet_ferna.png", 3, 17.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("ferna"), GalacticsonDimensions.FERNA_WORLD, 4, true).withGravity(1.0).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("saeris"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.saeris", "galacticube_galacticson:textures/gui/planet_saeris.png", 4, 16.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("saeris"), GalacticsonDimensions.SAERIS_WORLD, 4, false).withGravity(0.9).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("liora"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.liora", "galacticube_galacticson:textures/gui/planet_liora.png", 5, 18.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("liora"), GalacticsonDimensions.LIORA_WORLD, 4, true).withGravity(1.0).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("niria"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.niria", "galacticube_galacticson:textures/gui/planet_niria.png", 6, 16.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("niria"), GalacticsonDimensions.NIRIA_WORLD, 4, true).withGravity(0.95).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("talmar"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.talmar", "galacticube_galacticson:textures/gui/planet_talmar.png", 7, 15.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("talmar"), GalacticsonDimensions.TALMAR_WORLD, 4, false).withGravity(0.85).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("kvion"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.kvion", "galacticube_galacticson:textures/gui/planet_kvion.png", 8, 17.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("kvion"), GalacticsonDimensions.KVION_WORLD, 4, true).withGravity(1.05).withEnvironment(PlanetEnvironment.none().withOceanWorld(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("kartos"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.kartos", "galacticube_galacticson:textures/gui/planet_kartos.png", 9, 12.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("kartos"), GalacticsonDimensions.KARTOS_WORLD, 4, false).withGravity(0.45).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("fifth_belt"), son.id(), GalaxyObjectType.ASTEROID_FIELD, "gui.galacticube_galacticson.destination.fifth_belt", "galacticube_galacticson:textures/gui/planet_fifth_belt.png", 10, 0.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("fifth_belt"), GalacticsonDimensions.FIFTH_BELT_WORLD, 4, false).withGravity(0.05).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("envera"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.envera", "galacticube_galacticson:textures/gui/planet_envera.png", 11, 15.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("envera"), GalacticsonDimensions.ENVERA_WORLD, 4, false).withGravity(0.7).withEnvironment(PlanetEnvironment.none().withExtremeCold(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("nevaria"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.nevaria", "galacticube_galacticson:textures/gui/planet_nevaria.png", 12, 14.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("nevaria"), GalacticsonDimensions.NEVARIA_WORLD, 4, false).withGravity(0.6).withEnvironment(PlanetEnvironment.none().withExtremeCold(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("efirium"), son.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.efirium", "galacticube_galacticson:textures/gui/planet_efirium.png", 13, 19.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("efirium"), GalacticsonDimensions.EFIRIUM_WORLD, 4, false).withGravity(1.4).withEnvironment(PlanetEnvironment.none().withExtremeCold(true).withAcid(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("ksorin"), son.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube_galacticson.destination.ksorin", "galacticube_galacticson:textures/gui/planet_ksorin.png", 14, 22.0f, false, null));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("ilsara"), son.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube_galacticson.destination.ilsara", "galacticube_galacticson:textures/gui/planet_ilsara.png", 15, 18.0f, false, null));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("viria"), son.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube_galacticson.destination.viria", "galacticube_galacticson:textures/gui/planet_viria.png", 16, 20.0f, false, null));

		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("argenis"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.argenis", "galacticube_galacticson:textures/gui/planet_argenis.png", 1, 18.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("argenis"), GalacticsonDimensions.ARGENIS_WORLD, 4, false).withGravity(1.4).withEnvironment(PlanetEnvironment.none().withExtremeHeat(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("sairos"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.sairos", "galacticube_galacticson:textures/gui/planet_sairos.png", 2, 17.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("sairos"), GalacticsonDimensions.SAIROS_WORLD, 4, false).withGravity(1.1).withEnvironment(PlanetEnvironment.none().withExtremeHeat(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("fires"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.fires", "galacticube_galacticson:textures/gui/planet_fires.png", 3, 16.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("fires"), GalacticsonDimensions.FIRES_WORLD, 4, false).withGravity(1.3).withEnvironment(PlanetEnvironment.none().withExtremeHeat(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("dalor"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.dalor", "galacticube_galacticson:textures/gui/planet_dalor.png", 4, 16.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("dalor"), GalacticsonDimensions.DALOR_WORLD, 4, false).withGravity(1.0).withEnvironment(PlanetEnvironment.none().withExtremeHeat(true).withAcid(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("kearis"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.kearis", "galacticube_galacticson:textures/gui/planet_kearis.png", 5, 15.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("kearis"), GalacticsonDimensions.KEARIS_WORLD, 4, false).withGravity(0.9).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("nartis"), alpha.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube_galacticson.destination.nartis", "galacticube_galacticson:textures/gui/planet_nartis.png", 6, 22.0f, false, null));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("irfion"), alpha.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube_galacticson.destination.irfion", "galacticube_galacticson:textures/gui/planet_irfion.png", 7, 22.0f, false, null));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("seirn"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.seirn", "galacticube_galacticson:textures/gui/planet_seirn.png", 8, 14.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("seirn"), GalacticsonDimensions.SEIRN_WORLD, 4, false).withGravity(0.7).withEnvironment(PlanetEnvironment.none().withExtremeCold(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("toren"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.toren", "galacticube_galacticson:textures/gui/planet_toren.png", 9, 15.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("toren"), GalacticsonDimensions.TOREN_WORLD, 4, false).withGravity(0.8).withEnvironment(PlanetEnvironment.none().withExtremeCold(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("renis_belt"), alpha.id(), GalaxyObjectType.ASTEROID_FIELD, "gui.galacticube_galacticson.destination.renis_belt", "galacticube_galacticson:textures/gui/planet_renis_belt.png", 10, 0.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("renis_belt"), GalacticsonDimensions.RENIS_BELT_WORLD, 4, false).withGravity(0.05).withEnvironment(PlanetEnvironment.none()));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("erlis"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.erlis", "galacticube_galacticson:textures/gui/planet_erlis.png", 11, 12.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("erlis"), GalacticsonDimensions.ERLIS_WORLD, 4, false).withGravity(0.55).withEnvironment(PlanetEnvironment.none().withExtremeCold(true)));
		api.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("vion"), alpha.id(), GalaxyObjectType.PLANET, "gui.galacticube_galacticson.destination.vion", "galacticube_galacticson:textures/gui/planet_vion.png", 12, 11.0f, true, null));
		api.destinations().register(Destination.of(GalacticsonMod.id("vion"), GalacticsonDimensions.VION_WORLD, 4, false).withGravity(0.4).withEnvironment(PlanetEnvironment.none().withExtremeCold(true)));
		GalacticsonMod.LOGGER.info("Registered Galacticson systems Son + Alpha-Son (API {}).", GalacticubeApi.API_VERSION);
	}
}
