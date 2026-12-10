package ru.galacticube.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import ru.galacticube.api.registry.model.GalaxyObject;

@FunctionalInterface
public interface PlanetRegisterCallback {
	Event<PlanetRegisterCallback> EVENT = EventFactory.createArrayBacked(
			PlanetRegisterCallback.class,
			listeners -> obj -> {
				for (PlanetRegisterCallback cb : listeners) cb.onPlanetRegister(obj);
			}
	);

	void onPlanetRegister(GalaxyObject object);
}


