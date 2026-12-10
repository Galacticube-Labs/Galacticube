package ru.galacticube.client.render.weather;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Mars dust storm: vanilla snow.png sheets (red-tinted) + thick red haze fog.
 */
public final class MarsDustStormRenderer {
	private static final Identifier SNOW = new Identifier("textures/environment/snow.png");

	private MarsDustStormRenderer() {}

	public static void render(WorldRenderContext context) {
		float intensity = MarsDustStormClientState.getIntensity();
		if (intensity <= 0.01f) return;

		MinecraftClient client = MinecraftClient.getInstance();
		var world = context.world();
		if (world == null || client.player == null) return;

		LightmapTextureManager lightmap = client.gameRenderer.getLightmapTextureManager();
		lightmap.enable();

		renderHaze(context, intensity);
		renderSnow(context, intensity);

		lightmap.disable();
		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
	}

	/** Red atmospheric fog — independent of Iris/shader fog. */
	private static void renderHaze(WorldRenderContext context, float intensity) {
		var camera = context.camera();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.depthMask(false);
		RenderSystem.disableDepthTest();
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		MatrixStack matrices = context.matrixStack();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
		Matrix4f mat = matrices.peek().getPositionMatrix();

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

		for (int i = 0; i < 8; i++) {
			float t = (i + 1) / 8.0f;
			float z = -(3.0f + t * 40.0f);
			float half = 6.0f + t * 55.0f;
			int a = MathHelper.clamp((int) (36 * intensity * (0.4f + 0.6f * t)), 12, 110);
			buffer.vertex(mat, -half, -half, z).color(175, 50, 28, a).next();
			buffer.vertex(mat, half, -half, z).color(175, 50, 28, a).next();
			buffer.vertex(mat, half, half, z).color(175, 50, 28, a).next();
			buffer.vertex(mat, -half, half, z).color(175, 50, 28, a).next();
		}

		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
		RenderSystem.enableDepthTest();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}

	/**
	 * Soft snow sheets using vanilla snow.png — same camera basis as Venus rain
	 * (so it actually shows), but textured flakes not solid squares / rain streaks.
	 */
	private static void renderSnow(WorldRenderContext context, float intensity) {
		var world = context.world();
		var camera = context.camera();
		float time = world.getTime() + context.tickDelta();

		float windAng = (world.getTimeOfDay() / 24000f) * MathHelper.TAU;
		float windX = MathHelper.cos(windAng);
		float windZ = MathHelper.sin(windAng);

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
		RenderSystem.setShaderTexture(0, SNOW);
		RenderSystem.setShaderColor(1.0f, 0.32f, 0.16f, 1.0f);

		MatrixStack matrices = context.matrixStack();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
		Matrix4f matrix = matrices.peek().getPositionMatrix();

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

		int columns = (int) (220 * intensity);
		net.minecraft.util.math.random.Random random =
				net.minecraft.util.math.random.Random.create((world.getTime() / 2L) * 987234911L);

		for (int i = 0; i < columns; i++) {
			double bx = (random.nextDouble() - 0.5) * 36.0;
			double bz = (random.nextDouble() - 0.5) * 36.0;
			double by = random.nextDouble() * 24.0;

			// Slow fall + wind drift (snow speed, not rain)
			float speed = 0.08f + (i % 5) * 0.015f;
			double fall = (time * speed + i * 0.37) % 28.0;
			double x = bx + windX * fall * intensity * 1.6;
			double z = bz + windZ * fall * intensity * 1.6;
			double y = by - fall;
			if (y < -5) y += 30;

			float height = 2.8f + (i % 4) * 0.6f;
			float half = 0.55f;
			int alpha = MathHelper.clamp((int) (200 * intensity), 80, 255);

			float scroll = -((time * 0.12f) + i * 0.07f);
			float u0 = 0f, u1 = 1f;
			float v0 = scroll;
			float v1 = scroll + height * 0.35f;

			float x0 = (float) (x - half);
			float x1 = (float) (x + half);
			float y0 = (float) y;
			float y1 = (float) (y + height);
			float zz = (float) z;

			// Facing sheet (after -yaw)
			buffer.vertex(matrix, x0, y1, zz).texture(u0, v0).color(255, 255, 255, alpha).next();
			buffer.vertex(matrix, x1, y1, zz).texture(u1, v0).color(255, 255, 255, alpha).next();
			buffer.vertex(matrix, x1, y0, zz).texture(u1, v1).color(255, 255, 255, alpha).next();
			buffer.vertex(matrix, x0, y0, zz).texture(u0, v1).color(255, 255, 255, alpha).next();

			// Cross sheet for side angles
			float z0 = (float) (z - half);
			float z1 = (float) (z + half);
			float xx = (float) x;
			buffer.vertex(matrix, xx, y1, z0).texture(u0, v0).color(255, 255, 255, alpha).next();
			buffer.vertex(matrix, xx, y1, z1).texture(u1, v0).color(255, 255, 255, alpha).next();
			buffer.vertex(matrix, xx, y0, z1).texture(u1, v1).color(255, 255, 255, alpha).next();
			buffer.vertex(matrix, xx, y0, z0).texture(u0, v1).color(255, 255, 255, alpha).next();
		}

		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}
}
