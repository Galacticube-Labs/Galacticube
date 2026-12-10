package ru.galacticube.impl.api;

import net.fabricmc.loader.api.FabricLoader;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.event.GalaxyInitCallback;

public final class GalacticubeAddonLoader {
	private GalacticubeAddonLoader() {}

	public static void loadAddons(GalacticubeApi api) {
		// Allow addons to hook in before core freezes registries
		GalaxyInitCallback.EVENT.invoker().onGalaxyInit(api);

		for (GalacticubeAddon addon : FabricLoader.getInstance().getEntrypoints("galacticube:addon", GalacticubeAddon.class)) {
			try {
				addon.onInitialize(api);
			} catch (Throwable t) {
				GalacticubeMod.LOGGER.error("Galacticube addon failed to initialize: {}", addon.getClass().getName(), t);
			}
		}
	}
}


