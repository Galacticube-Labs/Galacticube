package ru.galacticube.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.api.registry.model.Destination;

/**
 * Fired after a successful rocket arrival teleport (landing module / parachute started).
 * {@code destination} is non-null when the target was registered via {@code destinations()}.
 */
@FunctionalInterface
public interface PlanetArriveCallback {
	Event<PlanetArriveCallback> EVENT = EventFactory.createArrayBacked(
			PlanetArriveCallback.class,
			listeners -> (player, origin, target, destination, shortDestination) -> {
				for (PlanetArriveCallback cb : listeners) {
					cb.onArrive(player, origin, target, destination, shortDestination);
				}
			}
	);

	void onArrive(
			ServerPlayerEntity player,
			ServerWorld originWorld,
			ServerWorld targetWorld,
			@Nullable Destination destination,
			String shortDestination
	);
}
