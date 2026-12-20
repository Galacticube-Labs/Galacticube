package ru.galacticube.client.render.sky;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCDimensions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Extra planet disks on the solar ecliptic (heliocentric neighbors — not moons).
 * <p>
 * Placement is a phase shift along the same day-arc as the sun:
 * Mars from Ceres stays near Sol (interior), Jupiter can sit near opposition.
 */
public final class SkyNeighborBodies {
	private SkyNeighborBodies() {}

	/**
	 * @param elongationDeg degrees along the ecliptic from the sun (+ = ahead on the day arc).
	 *                      Interior planets use small values; outer can use ~170° (opposition).
	 * @param eclipticLatDeg tiny north/south tilt off the ecliptic (usually 0–2°).
	 */
	public record Body(
			Identifier texture,
			float size,
			float elongationDeg,
			float eclipticLatDeg
	) {}

	private static final Identifier TEX_MERCURY = GalacticubeMod.id("textures/gui/planet_mercury.png");
	private static final Identifier TEX_MARS = GalacticubeMod.id("textures/gui/planet_mars.png");
	private static final Identifier TEX_JUPITER = GalacticubeMod.id("textures/gui/planet_jupiter.png");

	private static final Map<RegistryKey<World>, List<Body>> BY_WORLD = new HashMap<>();

	static {
		// Ceres (~2.7 AU): Mars inward (max elong ~33°), Jupiter outward (can be opposite Sol)
		BY_WORLD.put(GCDimensions.CERES_WORLD, List.of(
				new Body(TEX_MARS, 2.6f, 26.0f, 1.2f),
				new Body(TEX_JUPITER, 3.8f, 168.0f, 0.8f)
		));
		// Venus: Mercury as a tiny speck near Sol on the ecliptic
		BY_WORLD.put(GCDimensions.VENUS_WORLD, List.of(
				new Body(TEX_MERCURY, 0.85f, 11.0f, 0.5f)
		));
	}

	public static List<Body> forWorld(RegistryKey<World> world) {
		List<Body> list = BY_WORLD.get(world);
		return list == null ? List.of() : list;
	}
}
