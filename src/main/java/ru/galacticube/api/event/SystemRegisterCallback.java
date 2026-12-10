package ru.galacticube.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import ru.galacticube.api.registry.model.SolarSystem;

@FunctionalInterface
public interface SystemRegisterCallback {
	Event<SystemRegisterCallback> EVENT = EventFactory.createArrayBacked(
			SystemRegisterCallback.class,
			listeners -> system -> {
				for (SystemRegisterCallback cb : listeners) cb.onSystemRegister(system);
			}
	);

	void onSystemRegister(SolarSystem system);
}


