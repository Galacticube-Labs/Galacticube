package ru.galacticube.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.galacticube.api.registry.model.Destination;

/**
 * Fired once per server tick per player standing in a registered destination world.
 * Use for custom weather / radiation without patching Galacticube.
 */
@FunctionalInterface
public interface PlanetTickCallback {
	Event<PlanetTickCallback> EVENT = EventFactory.createArrayBacked(
			PlanetTickCallback.class,
			listeners -> (player, destination, tickCounter) -> {
				for (PlanetTickCallback cb : listeners) {
					cb.onPlanetTick(player, destination, tickCounter);
				}
			}
	);

	void onPlanetTick(ServerPlayerEntity player, Destination destination, int tickCounter);
}
