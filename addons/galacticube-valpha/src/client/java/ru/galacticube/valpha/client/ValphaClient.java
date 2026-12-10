package ru.galacticube.valpha.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import ru.galacticube.valpha.content.ValphaEntities;

public final class ValphaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ValphaEntities.BOB, BobRenderer::new);
	}
}
