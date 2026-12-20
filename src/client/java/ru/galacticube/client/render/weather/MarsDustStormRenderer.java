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
import ru.galacticube.GalacticubeMod;

/**
 * Martian dust storm: wind-blown ochre sheets, ground grit, and thick haze.
 * Not vanilla snow.
 */
public final class MarsDustStormRenderer {
	private static final Identifier DUST = GalacticubeMod.id("textures/environment/dust_storm.png");
	private static long lastWindSoundTick = Long.MIN_VALUE;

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
		renderWindSheets(context, intensity);
		renderGroundGrit(context, intensity);

		lightmap.disable();
		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

		long now = world.getTime();
		if (intensity > 0.4f && now != lastWindSoundTick && now % 40 == 0) {
			lastWindSoundTick = now;
			client.player.playSound(net.minecraft.sound.SoundEvents.ITEM_ELYTRA_FLYING, 0.16f * intensity, 0.5f);
		}
	}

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

		for (int i = 0; i < 10; i++) {
			float t = (i + 1) / 10.0f;
			float z = -(2.4f + t * 46.0f);
			float half = 5.5f + t * 62.0f;
			int a = MathHelper.clamp((int) (42 * intensity * (0.35f + 0.65f * t)), 10, 130);
			int r = 186;
			int g = 104;
			int b = 48;
			buffer.vertex(mat, -half, -half, z).color(r, g, b, a).next();
			buffer.vertex(mat, half, -half, z).color(r, g, b, a).next();
			buffer.vertex(mat, half, half, z).color(r, g, b, a).next();
			buffer.vertex(mat, -half, half, z).color(r, g, b, a).next();
		}

		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
		RenderSystem.enableDepthTest();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}

	/** Horizontal wind sheets — dust races sideways, not falling like snow. */
	private static void renderWindSheets(WorldRenderContext context, float intensity) {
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
		RenderSystem.setShaderTexture(0, DUST);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

		MatrixStack matrices = context.matrixStack();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
		Matrix4f matrix = matrices.peek().getPositionMatrix();

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

		int columns = (int) (160 * intensity);
		net.minecraft.util.math.random.Random random =
				net.minecraft.util.math.random.Random.create((world.getTime() / 3L) * 424242L);

		for (int i = 0; i < columns; i++) {
			double bx = (random.nextDouble() - 0.5) * 42.0;
			double bz = (random.nextDouble() - 0.5) * 42.0;
			double by = 0.4 + random.nextDouble() * 10.0;

			float speed = 0.22f + (i % 6) * 0.04f;
			double travel = (time * speed + i * 0.51) % 46.0;
			double x = bx + windX * travel * (0.7 + intensity);
			double z = bz + windZ * travel * (0.7 + intensity);
			double y = by + MathHelper.sin((time + i) * 0.08f) * 0.35;

			float len = 3.4f + (i % 5) * 0.55f;
			float half = 0.18f + (i % 3) * 0.05f;
			int alpha = MathHelper.clamp((int) (170 * intensity), 50, 230);

			float scroll = -((time * 0.18f) + i * 0.09f);
			float u0 = 0f, u1 = 1f;
			float v0 = scroll;
			float v1 = scroll + 0.55f;

			// Sheet stretched along wind
			float x0 = (float) (x - windX * len * 0.5);
			float x1 = (float) (x + windX * len * 0.5);
			float z0 = (float) (z - windZ * len * 0.5);
			float z1 = (float) (z + windZ * len * 0.5);
			float y0 = (float) (y - half);
			float y1 = (float) (y + half);

			buffer.vertex(matrix, x0, y1, z0).texture(u0, v0).color(255, 230, 190, alpha).next();
			buffer.vertex(matrix, x1, y1, z1).texture(u1, v0).color(255, 230, 190, alpha).next();
			buffer.vertex(matrix, x1, y0, z1).texture(u1, v1).color(255, 210, 160, alpha).next();
			buffer.vertex(matrix, x0, y0, z0).texture(u0, v1).color(255, 210, 160, alpha).next();
		}

		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}

	/** Low grit skimming the ground. */
	private static void renderGroundGrit(WorldRenderContext context, float intensity) {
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
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		MatrixStack matrices = context.matrixStack();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
		Matrix4f matrix = matrices.peek().getPositionMatrix();

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

		int n = (int) (90 * intensity);
		net.minecraft.util.math.random.Random random =
				net.minecraft.util.math.random.Random.create((world.getTime() / 2L) * 7771L);
		for (int i = 0; i < n; i++) {
			double bx = (random.nextDouble() - 0.5) * 28.0;
			double bz = (random.nextDouble() - 0.5) * 28.0;
			double travel = (time * 0.35f + i * 0.4) % 30.0;
			float x = (float) (bx + windX * travel);
			float z = (float) (bz + windZ * travel);
			float y = 0.05f + (i % 4) * 0.08f;
			float s = 0.08f + (i % 3) * 0.03f;
			int a = MathHelper.clamp((int) (140 * intensity), 40, 200);
			buffer.vertex(matrix, x - s, y + s, z).color(196, 118, 58, a).next();
			buffer.vertex(matrix, x + s, y + s, z).color(196, 118, 58, a).next();
			buffer.vertex(matrix, x + s, y - s, z).color(160, 84, 40, a).next();
			buffer.vertex(matrix, x - s, y - s, z).color(160, 84, 40, a).next();
		}

		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}
}
