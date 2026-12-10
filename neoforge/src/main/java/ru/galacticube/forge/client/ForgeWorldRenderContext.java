package ru.galacticube.forge.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import org.joml.Matrix4f;

/**
 * Forge counterpart of Fabric's {@code WorldRenderContext} for Galacticube's
 * custom sky, cloud, and weather renderers.
 */
public record ForgeWorldRenderContext(
		ClientWorld world,
		Camera camera,
		MatrixStack matrixStack,
		Matrix4f projectionMatrix,
		float tickDelta
) {}
