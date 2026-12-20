package ru.galacticube;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.GCFluids;
import ru.galacticube.content.GCItemGroup;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.GCScreenHandlers;
import ru.galacticube.content.GCSounds;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.content.rocket.RocketPlayerStateEvents;
import ru.galacticube.gameplay.MoonGameplay;
import ru.galacticube.impl.api.GalacticubeAddonLoader;
import ru.galacticube.impl.api.GalacticubeApiImpl;
import ru.galacticube.impl.api.GalaxyRegistryImpl;
import ru.galacticube.api.Galacticube;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.api.registry.model.StarType;
import ru.galacticube.impl.api.DestinationRegistryImpl;
import ru.galacticube.worldgen.GCWorldgen;
import ru.galacticube.worldgen.structure.GCStructures;

public class GalacticubeMod implements ModInitializer {
	public static final String MOD_ID = "galacticube";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		// === Addon API bootstrap ===
		var galaxyRegistry = new GalaxyRegistryImpl();
		var destinationRegistry = new ru.galacticube.impl.api.DestinationRegistryImpl();
		var api = new GalacticubeApiImpl(galaxyRegistry, destinationRegistry);
		Galacticube.setApi(api); // Set API instance for client access
		registerBuiltInGalaxy(galaxyRegistry);
		registerBuiltInDestinations(destinationRegistry);
		GalacticubeAddonLoader.loadAddons(api);
		galaxyRegistry.freeze();
		destinationRegistry.freeze();

		GCFluids.register();
		GCBlocks.register();
		GCBlockEntities.register();
		GCItems.register();
		ru.galacticube.content.GCRecipes.register();
		ru.galacticube.content.GCGameRules.register();
		ru.galacticube.content.ProximaContent.register();
		GCEntities.register();
		ru.galacticube.content.entities.PlanetHostileSpawns.register();
		GCItemGroup.register();
		GCSounds.register();
		GCScreenHandlers.register();
		GCDimensions.register();
		GCWorldgen.register();
		GCStructures.register();

		LunarRocketLaunchNetworking.registerC2S();
		ru.galacticube.content.station.StationNetworking.registerC2S();
		RocketPlayerStateEvents.register();
		ru.galacticube.gameplay.CrudeOilEffects.register();
		ru.galacticube.command.GCCommands.register();

		ServerTickEvents.END_SERVER_TICK.register(MoonGameplay::onServerTick);
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			ru.galacticube.content.GCGameRules.forceDisabled(server);
			validateDestinations(server, destinationRegistry);
		});

		LOGGER.info("Galacticube 2 initialized (v2.1.5, API {}).", ru.galacticube.api.GalacticubeApi.API_VERSION);
	}

	/** Warn if an addon registered a Destination whose dimension datapack is missing. */
	private static void validateDestinations(net.minecraft.server.MinecraftServer server,
			ru.galacticube.api.registry.DestinationRegistry destinations) {
		var known = server.getWorldRegistryKeys();
		for (var dest : destinations.all()) {
			if (!known.contains(dest.worldKey())) {
				LOGGER.error("Destination {} → {} is not in the world registry. Check data/.../dimension/{}.json",
						dest.id(), dest.worldKey().getValue(), dest.worldKey().getValue().getPath());
			}
		}
	}

	private static void registerBuiltInDestinations(DestinationRegistryImpl reg) {
		// Earth orbit — Mk II+, vacuum micro-g, player stations
		reg.register(Destination.of(
				GalacticubeMod.id("earth_orbit"),
				GCDimensions.EARTH_ORBIT_WORLD,
				2,
				false
		).withGravity(0.08));
	}

	private static void registerBuiltInGalaxy(GalaxyRegistryImpl reg) {
		var sol = new SolarSystem(GalacticubeMod.id("sol"), StarType.G, 0xFFFFD700, 1.0f, 1.0f)
				.withSortOrder(0);
		reg.registerSystem(sol);

		// Планеты (parentId = null). orbitIndex с запасом, чтобы иконки не слипались на карте.
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("mercury"), sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.mercury", "textures/gui/planet_mercury.png", 1, 14f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("venus"), sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.venus", "textures/gui/planet_venus.png", 3, 16f, true, null));
		var earthId = GalacticubeMod.id("earth");
		reg.registerObject(new GalaxyObject(earthId, sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.earth", "textures/gui/planet_earth.png", 5, 18f, true, null));
		var marsId = GalacticubeMod.id("mars");
		reg.registerObject(new GalaxyObject(marsId, sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.mars", "textures/gui/planet_mars.png", 7, 15f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("phobos"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.phobos", "textures/gui/phobos.png", 7, 6f, true, marsId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("deimos"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.deimos", "textures/gui/deimos.png", 7, 5f, true, marsId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("asteroid_belt"), sol.id(), GalaxyObjectType.ASTEROID_FIELD, "gui.galacticube.destination.asteroid_belt", null, 9, 0f, true, null));
		
		// Газовые гиганты (parentId = null)
		var jupiterId = GalacticubeMod.id("jupiter");
		var saturnId = GalacticubeMod.id("saturn");
		var uranusId = GalacticubeMod.id("uranus");
		var neptuneId = GalacticubeMod.id("neptune");
		
		reg.registerObject(new GalaxyObject(jupiterId, sol.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube.destination.jupiter", "textures/gui/planet_jupiter.png", 12, 22f, false, null));
		reg.registerObject(new GalaxyObject(saturnId, sol.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube.destination.saturn", "textures/gui/planet_saturn.png", 15, 20f, false, null));
		reg.registerObject(new GalaxyObject(uranusId, sol.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube.destination.uranus", "textures/gui/planet_uranus.png", 18, 18f, false, null));
		reg.registerObject(new GalaxyObject(neptuneId, sol.id(), GalaxyObjectType.GAS_GIANT, "gui.galacticube.destination.neptune", "textures/gui/planet_neptune.png", 21, 18f, false, null));
		
		// Карликовые планеты / пояс Койпера
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("ceres"), sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.ceres", "textures/gui/planet_ceres.png", 9, 12f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("pluto"), sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.pluto", "textures/gui/planet_pluto.png", 24, 14f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("deedee"), sol.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.deedee", "textures/gui/planet_deedee.png", 92, 11f, true, null));

		// Луна Земли (раньше не была в реестре — на карте не появлялась)
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("moon"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.moon", "textures/gui/planet_moon.png", 5, 10f, true, earthId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("earth_orbit"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.earth_orbit", "textures/gui/orbital_station.png", 5, 9f, true, earthId));

		// Спутники Юпитера
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("io"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.io", "textures/gui/moon_io.png", 12, 10f, true, jupiterId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("europa"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.europa", "textures/gui/moon_europa.png", 12, 11f, true, jupiterId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("ganymede"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.ganymede", "textures/gui/moon_ganymede.png", 12, 12f, true, jupiterId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("callisto"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.callisto", "textures/gui/moon_callisto.png", 12, 11f, true, jupiterId));
		
		// Спутники Сатурна (+ кольца как высадка)
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("saturn_rings"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.saturn_rings", "textures/gui/saturn_rings.png", 15, 7f, true, saturnId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("titan"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.titan", "textures/gui/moon_titan.png", 15, 12f, true, saturnId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("enceladus"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.enceladus", "textures/gui/moon_enceladus.png", 15, 9f, true, saturnId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("rhea"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.rhea", "textures/gui/moon_rhea.png", 15, 10f, true, saturnId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("iapetus"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.iapetus", "textures/gui/moon_iapetus.png", 15, 8f, true, saturnId));
		
		// Спутники Урана
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("miranda"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.miranda", "textures/gui/moon_miranda.png", 18, 8f, true, uranusId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("ariel"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.ariel", "textures/gui/moon_ariel.png", 18, 9f, true, uranusId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("umbriel"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.umbriel", "textures/gui/moon_umbriel.png", 18, 9.5f, true, uranusId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("titania"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.titania", "textures/gui/moon_titania.png", 18, 10f, true, uranusId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("oberon"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.oberon", "textures/gui/moon_oberon.png", 18, 11f, true, uranusId));
		
		// Спутники Нептуна
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("triton"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.triton", "textures/gui/moon_triton.png", 21, 11f, true, neptuneId));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("nereid"), sol.id(), GalaxyObjectType.MOON, "gui.galacticube.destination.nereid", "textures/gui/moon_nereid.png", 21, 8f, true, neptuneId));
		
		// ========== ALPHA CENTAURI SYSTEM (A + B + Proxima on one map) ==========
		// Navigator lists a single "Alpha Centauri"; B and Proxima stay registered but hidden.
		var alphaCentauriBId = GalacticubeMod.id("alpha_centauri_b");
		var alphaCentauriA = new SolarSystem(GalacticubeMod.id("alpha_centauri_a"), StarType.G, 0xFFFFF0E0, 1.1f, 1.15f)
				.withSortOrder(10)
				.withCompanion(alphaCentauriBId)
				.withDisplayKeys(
						"gui.galacticube.system.alpha_centauri",
						"gui.galacticube.system.alpha_centauri_short",
						"gui.galacticube.system.alpha_centauri_header");
		reg.registerSystem(alphaCentauriA);

		reg.registerObject(new GalaxyObject(GalacticubeMod.id("alpha_centauri_a_b"), alphaCentauriA.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.alpha_centauri_a_b", "textures/gui/planet_alpha_centauri_a_b.png", 1, 22f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("alpha_centauri_a_c"), alphaCentauriA.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.alpha_centauri_a_c", "textures/gui/planet_alpha_centauri_a_c.png", 2, 18f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("alpha_centauri_a_d"), alphaCentauriA.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.alpha_centauri_a_d", "textures/gui/planet_alpha_centauri_a_d.png", 3, 20f, true, null));

		var alphaCentauriB = new SolarSystem(alphaCentauriBId, StarType.K, 0xFFFFA500, 0.9f, 0.9f)
				.withSortOrder(11)
				.withCompanion(GalacticubeMod.id("alpha_centauri_a"))
				.withListedInNavigator(false);
		reg.registerSystem(alphaCentauriB);

		reg.registerObject(new GalaxyObject(GalacticubeMod.id("alpha_centauri_b_b"), alphaCentauriB.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.alpha_centauri_b_b", "textures/gui/planet_alpha_centauri_b_b.png", 1, 20f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("alpha_centauri_b_c"), alphaCentauriB.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.alpha_centauri_b_c", "textures/gui/planet_alpha_centauri_b_c.png", 2, 16f, true, null));

		// Proxima — M-dwarf of the same cluster (not a separate navigator entry).
		var proxima = new SolarSystem(GalacticubeMod.id("proxima"), StarType.M, 0xFFFF3A2A, 0.5f, 0.45f)
				.withSortOrder(12)
				.withCompanion(GalacticubeMod.id("alpha_centauri_a"))
				.withListedInNavigator(false);
		reg.registerSystem(proxima);
		// Proxima d — scorched inner planet (short year)
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("proxima_d"), proxima.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.proxima_d", "textures/gui/planet_proxima_d.png", 1, 14f, true, null));
		// Proxima b — temperate rocky world in the habitable zone
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("proxima_b"), proxima.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.proxima_b", "textures/gui/planet_proxima_b.png", 2, 20f, true, null));
		// Proxima c — cold outer super-Earth
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("proxima_c"), proxima.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.proxima_c", "textures/gui/planet_proxima_c.png", 3, 24f, true, null));

		// ========== REAL EXOPLANET SYSTEMS (Kepler / K2 / GJ / TOI) ==========
		// Kepler-22 (G-type star). Known: Kepler-22b (ocean world)
		var kepler22 = new SolarSystem(GalacticubeMod.id("kepler_22"), StarType.G, 0xFFFFF3D6, 1.0f, 1.0f).withSortOrder(20);
		reg.registerSystem(kepler22);
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("kepler_22b"), kepler22.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.kepler_22b", "textures/gui/planet_kepler_22b.png", 1, 24f, true, null));

		// Kepler-138 (M-type star). Planets: b, c, d (water worlds).
		var kepler138 = new SolarSystem(GalacticubeMod.id("kepler_138"), StarType.M, 0xFFFF4A2A, 0.55f, 0.62f).withSortOrder(21);
		reg.registerSystem(kepler138);
		// Kepler-138 b (water world)
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("kepler_138b"), kepler138.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.kepler_138b", "textures/gui/planet_kepler_138b.png", 1, 18f, true, null));
		// Kepler-138 c/d (water worlds)
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("kepler_138c"), kepler138.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.kepler_138c", "textures/gui/planet_kepler_138c.png", 2, 20f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("kepler_138d"), kepler138.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.kepler_138d", "textures/gui/planet_kepler_138d.png", 3, 20f, true, null));

		// K2-18 (M-type star). Planet: K2-18 b (Hycean), K2-18 c.
		var k2_18 = new SolarSystem(GalacticubeMod.id("k2_18"), StarType.M, 0xFFFF3A1E, 0.50f, 0.60f).withSortOrder(22);
		reg.registerSystem(k2_18);
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("k2_18b"), k2_18.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.k2_18b", "textures/gui/planet_k2_18b.png", 1, 22f, true, null));
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("k2_18c"), k2_18.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.k2_18c", "textures/gui/planet_k2_18c.png", 2, 18f, true, null));

		// GJ 1214 (M-type star). Planet: GJ 1214 b (mini-Neptune, water-gas, no solid surface)
		var gj1214 = new SolarSystem(GalacticubeMod.id("gj_1214"), StarType.M, 0xFFFF2E18, 0.48f, 0.58f).withSortOrder(23);
		reg.registerSystem(gj1214);
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("gj_1214b"), gj1214.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.gj_1214b", "textures/gui/planet_gj_1214b.png", 1, 22f, true, null));

		// TOI-1452 (M-type star). Planet: TOI-1452 b (water world)
		var toi1452 = new SolarSystem(GalacticubeMod.id("toi_1452"), StarType.M, 0xFFFF3A1E, 0.52f, 0.60f).withSortOrder(24);
		reg.registerSystem(toi1452);
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("toi_1452b"), toi1452.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.toi_1452b", "textures/gui/planet_toi_1452b.png", 1, 22f, true, null));

		// Barnard's Star (M4V red dwarf, ~6 ly). Confirmed: Barnard's Star b; c/d are game worlds.
		var barnard = new SolarSystem(GalacticubeMod.id("barnard"), StarType.M, 0xFFFF2A14, 0.42f, 0.50f)
				.withSortOrder(25)
				.withDisplayKeys(
						"gui.galacticube.system.barnard",
						"gui.galacticube.system.barnard_short",
						"gui.galacticube.system.barnard_header");
		reg.registerSystem(barnard);
		// b — hot tidally locked rocky (confirmed)
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("barnard_b"), barnard.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.barnard_b", "textures/gui/planet_barnard_b.png", 1, 16f, true, null));
		// c — cooler rocky temperate belt
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("barnard_c"), barnard.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.barnard_c", "textures/gui/planet_barnard_c.png", 2, 20f, true, null));
		// d — cold outer ice-rock
		reg.registerObject(new GalaxyObject(GalacticubeMod.id("barnard_d"), barnard.id(), GalaxyObjectType.PLANET, "gui.galacticube.destination.barnard_d", "textures/gui/planet_barnard_d.png", 3, 18f, true, null));

		// (Removed) Fictional system K2V: hidden from galactic map per request.
	}
}


