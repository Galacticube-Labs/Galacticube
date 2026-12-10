package ru.galacticube.api.event;

import net.minecraft.server.network.ServerPlayerEntity;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.forge.ForgeEvent;

@FunctionalInterface
public interface PlanetTickCallback {
	ForgeEvent<PlanetTickCallback> EVENT = new ForgeEvent<>(
			new PlanetTickCallback[0],
			listeners -> (player, destination, tickCounter) -> {
				for (PlanetTickCallback cb : listeners) {
					cb.onPlanetTick(player, destination, tickCounter);
				}
			}
	);

	void onPlanetTick(ServerPlayerEntity player, Destination destination, int tickCounter);
}
