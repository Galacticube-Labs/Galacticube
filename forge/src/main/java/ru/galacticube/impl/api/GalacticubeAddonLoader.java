package ru.galacticube.impl.api;

import ru.galacticube.GalacticubeMod;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.event.GalaxyInitCallback;

import java.util.ServiceLoader;

public final class GalacticubeAddonLoader {
	private GalacticubeAddonLoader() {}

	public static void loadAddons(GalacticubeApi api) {
		GalaxyInitCallback.EVENT.invoker().onGalaxyInit(api);

		for (GalacticubeAddon addon : ServiceLoader.load(GalacticubeAddon.class)) {
			try {
				addon.onInitialize(api);
			} catch (Throwable t) {
				GalacticubeMod.LOGGER.error("Galacticube addon failed to initialize: {}", addon.getClass().getName(), t);
			}
		}
	}
}
