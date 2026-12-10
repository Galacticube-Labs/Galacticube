package ru.galacticube.galacticson.client;

import net.fabricmc.api.ClientModInitializer;
import ru.galacticube.galacticson.GalacticsonMod;

public final class GalacticsonClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		GalacticsonMod.LOGGER.info("Galacticson client ready.");
	}
}
