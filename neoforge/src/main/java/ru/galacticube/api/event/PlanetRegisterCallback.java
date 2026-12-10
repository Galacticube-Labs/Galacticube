package ru.galacticube.api.event;

import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.forge.ForgeEvent;

@FunctionalInterface
public interface PlanetRegisterCallback {
	ForgeEvent<PlanetRegisterCallback> EVENT = new ForgeEvent<>(
			new PlanetRegisterCallback[0],
			listeners -> obj -> {
				for (PlanetRegisterCallback cb : listeners) cb.onPlanetRegister(obj);
			}
	);

	void onPlanetRegister(GalaxyObject object);
}
