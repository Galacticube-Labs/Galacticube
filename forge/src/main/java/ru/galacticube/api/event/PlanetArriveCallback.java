package ru.galacticube.api.event;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.forge.ForgeEvent;

@FunctionalInterface
public interface PlanetArriveCallback {
	ForgeEvent<PlanetArriveCallback> EVENT = new ForgeEvent<>(
			new PlanetArriveCallback[0],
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
