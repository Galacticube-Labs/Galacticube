package ru.galacticube.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import ru.galacticube.api.GalacticubeApi;

/**
 * Fired once during Galacticube init, before registries are frozen.
 */
@FunctionalInterface
public interface GalaxyInitCallback {
	Event<GalaxyInitCallback> EVENT = EventFactory.createArrayBacked(
			GalaxyInitCallback.class,
			listeners -> api -> {
				for (GalaxyInitCallback cb : listeners) cb.onGalaxyInit(api);
			}
	);

	void onGalaxyInit(GalacticubeApi api);
}


