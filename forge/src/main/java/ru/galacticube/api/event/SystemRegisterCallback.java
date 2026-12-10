package ru.galacticube.api.event;

import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.forge.ForgeEvent;

@FunctionalInterface
public interface SystemRegisterCallback {
	ForgeEvent<SystemRegisterCallback> EVENT = new ForgeEvent<>(
			new SystemRegisterCallback[0],
			listeners -> system -> {
				for (SystemRegisterCallback cb : listeners) cb.onSystemRegister(system);
			}
	);

	void onSystemRegister(SolarSystem system);
}
