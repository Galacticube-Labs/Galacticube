package ru.galacticube.galacticson;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.galacticube.galacticson.content.GalacticsonBlocks;
import ru.galacticube.galacticson.worldgen.GalacticsonWorldgen;

public final class GalacticsonMod implements ModInitializer {
	public static final String MOD_ID = "galacticube_galacticson";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		GalacticsonBlocks.register();
		GalacticsonWorldgen.register();
		LOGGER.info("Galacticson addon loaded (Son + Alpha-Son).");
	}
}
