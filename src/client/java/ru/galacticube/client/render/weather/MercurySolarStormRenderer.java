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
 * Visible solar-storm atmosphere on Mercury: corona wash, pulsing glare, streak rays.
 * Warning phase ramps in; active storm is harsh white-orange.
 */
public final class MercurySolarStormRenderer {
	private MercurySolarStormRenderer() {}

	public static void render(WorldRenderContext context) {
		float strength = MercurySolarStormClientState.getVisualStrength();
		if (strength <= 0.02f) return;

		boolean warning = MercurySolarStormClientState.isWarning();
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null) return;

		float time = client.world.getTime() + context.tickDelta();
		float pulse = warning
				? 0.55f + 0.45f * MathHelper.sin(time * 0.25f)
				: 0.75f + 0.25f * MathHelper.sin(time * 0.55f);

		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		MatrixStack matrices = context.matrixStack();
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-context.camera().getYaw()));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(context.camera().getPitch()));
		Matrix4f mat = matrices.peek().getPositionMatrix();

		Tessellator tess = Tessellator.getInstance();
		BufferBuilder buf = tess.getBuffer();
		buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

		// Extra atmosphere wash on top of skybox color change
		float a = strength * pulse * (warning ? 0.45f : 0.65f);
		float r = warning ? 1.0f : 1.0f;
		float g = warning ? 0.45f : 0.58f;
		float b = warning ? 0.08f : 0.20f;
		float s = 90.0f;
		// Full-sky wash
		quad(buf, mat, -s, -s, -s, s, -s, -s, s, s, -s, -s, s, -s, r, g, b, a);
		quad(buf, mat, -s, -s, s, -s, s, s, s, s, s, s, -s, s, r, g, b, a * 0.85f);
		quad(buf, mat, -s, s, -s, -s, s, s, s, s, s, s, s, -s, r, g * 0.9f, b, a * 0.7f);
		quad(buf, mat, -s, -s, -s, s, -s, -s, s, -s, s, -s, -s, s, r * 0.7f, g * 0.5f, b * 0.3f, a * 0.4f);

		// Radial rays toward sun direction (up/forward bias)
		int rays = warning ? 8 : 14;
		float rayA = strength * (warning ? 0.22f : 0.40f) * pulse;
		for (int i = 0; i < rays; i++) {
			float ang = (float) (i * Math.PI * 2.0 / rays + time * 0.02);
			float x0 = MathHelper.sin(ang) * 8f;
			float z0 = MathHelper.cos(ang) * 8f;
			float x1 = MathHelper.sin(ang) * 70f;
			float z1 = MathHelper.cos(ang) * 70f;
			float w = 1.2f + (i % 3) * 0.6f;
			float nx = MathHelper.cos(ang) * w;
			float nz = -MathHelper.sin(ang) * w;
			quad(buf, mat,
					x0 - nx, 20f, z0 - nz,
					x0 + nx, 20f, z0 + nz,
					x1 + nx, 55f, z1 + nz,
					x1 - nx, 55f, z1 - nz,
					1.0f, warning ? 0.75f : 0.9f, warning ? 0.25f : 0.55f, rayA);
		}

		BufferRenderer.drawWithGlobalProgram(buf.end());
		matrices.pop();

		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
		RenderSystem.disableBlend();
	}

	private static void quad(BufferBuilder buf, Matrix4f mat,
							 float x1, float y1, float z1,
							 float x2, float y2, float z2,
							 float x3, float y3, float z3,
							 float x4, float y4, float z4,
							 float r, float g, float b, float a) {
		int R = MathHelper.clamp((int) (r * 255), 0, 255);
		int G = MathHelper.clamp((int) (g * 255), 0, 255);
		int B = MathHelper.clamp((int) (b * 255), 0, 255);
		int A = MathHelper.clamp((int) (a * 255), 0, 255);
		buf.vertex(mat, x1, y1, z1).color(R, G, B, A).next();
		buf.vertex(mat, x2, y2, z2).color(R, G, B, A).next();
		buf.vertex(mat, x3, y3, z3).color(R, G, B, A).next();
		buf.vertex(mat, x4, y4, z4).color(R, G, B, A).next();
	}
}
