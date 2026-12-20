package ru.galacticube.gameplay;

import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import ru.galacticube.api.Galacticube;
import ru.galacticube.api.registry.model.Destination;

import java.util.Optional;

/**
 * Shared vacuum / breathable detection for players and mobs.
 * Habitable destinations register {@link Destination#breathable()}{@code = true}.
 * Worlds with planetary gravity and no breathable destination are vacuum.
 */
public final class PlanetAtmosphere {
	private PlanetAtmosphere() {}

	public static Optional<Destination> destinationFor(RegistryKey<World> worldKey) {
		try {
			var api = Galacticube.api();
			if (api == null) return Optional.empty();
			return api.destinations().byWorld(worldKey);
		} catch (Throwable ignored) {
			return Optional.empty();
		}
	}

	/**
	 * {@code true} when entities need life support outdoors
	 * (unless native / in an oxygen bubble).
	 */
	public static boolean isVacuumWorld(RegistryKey<World> worldKey) {
		if (worldKey == null) return false;
		Optional<Destination> destOpt = destinationFor(worldKey);
		if (destOpt.isPresent()) {
			return !destOpt.get().breathable();
		}
		// Legacy: any world in the planetary gravity table is treated as vacuum
		return PlanetGravity.factorFor(worldKey) != null;
	}

	/** Overworld / breathable destinations — no vacuum drain. */
	public static boolean isBreathableWorld(RegistryKey<World> worldKey) {
		return !isVacuumWorld(worldKey);
	}
}
