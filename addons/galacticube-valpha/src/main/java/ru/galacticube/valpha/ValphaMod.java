package ru.galacticube.valpha;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.galacticube.valpha.content.ValphaEntities;

public final class ValphaMod implements ModInitializer {
	public static final String MOD_ID = "galacticube_valpha";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ValphaEntities.register();
		LOGGER.info("Galacticube Valpha addon loaded (Astra / Bob).");
	}
}
