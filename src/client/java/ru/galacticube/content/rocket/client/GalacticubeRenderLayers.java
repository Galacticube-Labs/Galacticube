package ru.galacticube.content.rocket.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

/**
 * Rocket render layer with backface culling enabled so zero-thickness hull planes
 * (which emit opposing front/back quads in {@code ModelPart.Cuboid}) never Z-fight
 * with themselves, while remaining visible from both sides and compatible with Iris/Oculus.
 */
public final class GalacticubeRenderLayers {
	private GalacticubeRenderLayers() {}

	public static RenderLayer rocketCutout(Identifier texture) {
		return RenderLayer.getEntityCutout(texture);
	}
}
