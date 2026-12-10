package ru.galacticube.client.render.weather;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/**
 * Venus acid weather as standard rain geometry tinted green.
 */
public final class VenusAcidRainRenderer {
	private VenusAcidRainRenderer() {}

	public static void render(WorldRenderContext context) {
		var world = context.world();
		float rain = Math.max(
				world.getRainGradient(context.tickDelta()),
				VenusAcidRainClientState.getIntensity());
		if (rain <= 0.01f) return;

		MinecraftClient client = MinecraftClient.getInstance();
		var camera = context.camera();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		MatrixStack matrices = context.matrixStack();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
		Matrix4f matrix = matrices.peek().getPositionMatrix();

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

		float time = world.getTime() + context.tickDelta();
		int count = (int) (1200 * rain);
		net.minecraft.util.math.random.Random random = net.minecraft.util.math.random.Random.create(
				(world.getTime() / 2L) * 987234911L);

		for (int i = 0; i < count; i++) {
			double bx = (random.nextDouble() - 0.5) * 36.0;
			double bz = (random.nextDouble() - 0.5) * 36.0;
			double by = random.nextDouble() * 26.0;

			// Vanilla-like rain: fast vertical fall with slight slant
			double fall = (time * 0.85 + i * 0.17) % 28.0;
			double x = bx + fall * 0.04;
			double z = bz;
			double y = by - fall;
			if (y < -5) y += 30;

			float width = 0.028f;
			float length = 0.7f + (i % 4) * 0.18f;
			int alpha = MathHelper.clamp((int) (220 * rain), 60, 240);
			// Acid green
			int r = 55 + (i % 25);
			int g = 200 + (i % 40);
			int b = 45 + (i % 30);

			float x0 = (float) (x - width);
			float x1 = (float) (x + width);
			float y0 = (float) y;
			float y1 = (float) (y + length);
			float zz = (float) z;

			buffer.vertex(matrix, x0, y1, zz).color(r, g, b, alpha).next();
			buffer.vertex(matrix, x1, y1, zz).color(r, g, b, alpha).next();
			buffer.vertex(matrix, x1, y0, zz).color(r, g, b, alpha).next();
			buffer.vertex(matrix, x0, y0, zz).color(r, g, b, alpha).next();
		}

		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}
}
