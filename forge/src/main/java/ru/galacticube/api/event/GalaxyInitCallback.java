package ru.galacticube.api.event;

import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.forge.ForgeEvent;

@FunctionalInterface
public interface GalaxyInitCallback {
	ForgeEvent<GalaxyInitCallback> EVENT = new ForgeEvent<>(
			new GalaxyInitCallback[0],
			listeners -> api -> {
				for (GalaxyInitCallback cb : listeners) cb.onGalaxyInit(api);
			}
	);

	void onGalaxyInit(GalacticubeApi api);
}
