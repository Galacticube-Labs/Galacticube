package ru.galacticube.gameplay.weather;

import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCDimensions;

import java.util.Set;

/**
 * Vanilla rain cycles run in every ServerWorld. Iris draws precip from {@code rainStrength}
 * even when biomes have {@code has_precipitation: false}.
 *
 * <p>Real-world snowfall / solid precip we allow as vanilla weather:
 * <ul>
 *   <li>Overworld (Earth) — untouched</li>
 *   <li>Pluto — N<sub>2</sub> ice / frost cycles</li>
 *   <li>Triton — N<sub>2</sub> frost / snow</li>
 * </ul>
 * Mars polar CO<sub>2</sub> snow is not driven by world-wide rain (Iris would snow the equator);
 * Venus acid rain is owned by {@link VenusAcidRainManager}. Everywhere else under
 * {@code galacticube:} is forced clear (Moon, Mercury, vacuum moons, exoplanets, …).
 */
public final class PlanetWeatherGuard {
	private PlanetWeatherGuard() {}

	/** Solar-system bodies where solid precip actually occurs (vanilla snow cycle OK). */
	private static final Set<RegistryKey<World>> REAL_SNOW_WORLDS = Set.of(
			GCDimensions.PLUTO_WORLD,
			GCDimensions.TRITON_WORLD
	);

	public static void tick(MinecraftServer server) {
		for (ServerWorld world : server.getWorlds()) {
			RegistryKey<World> key = world.getRegistryKey();
			if (!GalacticubeMod.MOD_ID.equals(key.getValue().getNamespace())) {
				continue;
			}
			if (key.equals(GCDimensions.VENUS_WORLD)) {
				continue; // acid rain manager owns weather flag
			}
			if (REAL_SNOW_WORLDS.contains(key)) {
				continue; // allow vanilla rain→snow cycle
			}
			if (world.isRaining() || world.isThundering()) {
				world.setWeather(6000, 0, false, false);
			}
		}
	}
}
