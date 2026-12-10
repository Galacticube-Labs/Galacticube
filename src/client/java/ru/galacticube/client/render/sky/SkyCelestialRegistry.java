package ru.galacticube.client.render.sky;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Maps Galacticube worlds to their {@link PlanetSkyConfig} (+ optional binary style)
 * so Iris post-composite can redraw the sun and companion/parent bodies that the
 * sky-pass skips when a shader pack is active.
 */
public final class SkyCelestialRegistry {
	private SkyCelestialRegistry() {}

	public record Entry(PlanetSkyConfig config, ProximaSkyStyle style) {
		public Entry(PlanetSkyConfig config) {
			this(config, null);
		}

		/** True when this world ships the baked red-dwarf sun texture (not Sol / K-star tints). */
		public boolean isRedDwarf() {
			return config.sunTexture().equals(PlanetSkyConfig.RED_DWARF_SUN);
		}
	}

	private static final Map<RegistryKey<World>, Entry> ENTRIES = new HashMap<>();

	public static void register(RegistryKey<World> world, PlanetSkyConfig config) {
		ENTRIES.put(world, new Entry(config));
	}

	public static void register(RegistryKey<World> world, PlanetSkyConfig config, ProximaSkyStyle style) {
		ENTRIES.put(world, new Entry(config, style));
	}

	public static Optional<Entry> get(RegistryKey<World> world) {
		return Optional.ofNullable(ENTRIES.get(world));
	}

	/**
	 * Iris/vanilla sun bind override for the current client world.
	 * {@code null} = leave {@code sun.png} / {@code sun_white.png} alone.
	 */
	public static Identifier redDwarfSunOverride() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null) return null;
		ClientWorld world = client.world;
		if (world == null) return null;
		Entry entry = ENTRIES.get(world.getRegistryKey());
		if (entry == null || !entry.isRedDwarf()) return null;
		return PlanetSkyConfig.RED_DWARF_SUN;
	}
}
