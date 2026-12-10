package ru.galacticube.client.render.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.client.compat.IrisCompat;
import ru.galacticube.content.GCDimensions;

/**
 * Thin Martian sky: dark reddish wash + stars + Sol + Phobos/Deimos
 * (not a solid Venus-style atmosphere fill).
 * <p>
 * Iris: moon billboards drawn in sky pass become black silhouettes
 * (deferred gbuffer ignores custom sky textures). Draw them after composite
 * via {@link #renderIrisMoons} instead — same pattern as rocket ascent sky.
 */
public final class MarsVacuumSkyRenderer implements DimensionRenderingRegistry.SkyRenderer {
	// Keep previous GUI sprites until sky replacements are approved
	private static final Identifier TEX_PHOBOS = GalacticubeMod.id("textures/gui/phobos.png");
	private static final Identifier TEX_DEIMOS = GalacticubeMod.id("textures/gui/deimos.png");
	private static final Identifier TEX_EARTH = GalacticubeMod.id("textures/gui/planet_earth.png");
	/**
	 * Earth from Mars: true opposition disk ≈ 25″ (~1/50 of Sol). Sol draw size ≈ 25 → raw ≈ 0.5.
	 * Kept slightly above true scale so it remains a readable speck, not a second moon.
	 */
	private static final float EARTH_SIZE = 0.85f;

	private final GalacticSkyRenderer vacuum = new GalacticSkyRenderer(PlanetSkyConfigs.MARS);

	@Override
	public void render(WorldRenderContext context) {
		vacuum.render(context);

		ClientWorld world = context.world();
		if (world == null) return;

		float tickDelta = context.tickDelta();
		float skyAngle = world.getSkyAngle(tickDelta);

		MatrixStack matrices = context.matrixStack();
		BufferBuilder buffer = Tessellator.getInstance().getBuffer();

		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.enableBlend();

		boolean iris = IrisCompat.isShaderPackInUse();
		// Iris already blooms the vanilla sun — our blue aureole becomes a detached glow blob.
		if (!iris) {
			drawBlueSunsetAureole(matrices, buffer, skyAngle);
			drawMoonsVanilla(matrices, buffer, world, tickDelta, skyAngle);
		}

		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
	}

	/**
	 * Iris post-composite: Phobos/Deimos as bright textured billboards in view space.
	 */
	public static void renderIrisMoons(Camera camera, Matrix4f projection, float tickDelta) {
		if (!IrisCompat.isShaderPackInUse()) return;
		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		if (world == null || !world.getRegistryKey().equals(GCDimensions.MARS_WORLD)) return;
		if (camera == null || projection == null) return;

		float skyAngle = world.getSkyAngle(tickDelta);
		MatrixStack matrices = new MatrixStack();
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));

		RenderSystem.backupProjectionMatrix();
		RenderSystem.setProjectionMatrix(projection, com.mojang.blaze3d.systems.VertexSorter.BY_DISTANCE);
		// Depth ON so crater rims / terrain cover Sol and moons instead of drawing over them
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		float fogStart = RenderSystem.getShaderFogStart();
		float fogEnd = RenderSystem.getShaderFogEnd();
		float[] fogColor = RenderSystem.getShaderFogColor();
		RenderSystem.setShaderFogStart(Float.MAX_VALUE);
		RenderSystem.setShaderFogEnd(Float.MAX_VALUE);

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		// Sun first (vanilla angle → Iris bloom matches), then moons
		GalacticSkyRenderer.drawIrisSun(matrices, buffer, skyAngle, PlanetSkyConfigs.MARS);
		drawMoonsCore(matrices, buffer, world, tickDelta, skyAngle, true);

		RenderSystem.setShaderFogStart(fogStart);
		RenderSystem.setShaderFogEnd(fogEnd);
		RenderSystem.setShaderFogColor(fogColor[0], fogColor[1], fogColor[2], fogColor.length > 3 ? fogColor[3] : 1.0f);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
		RenderSystem.restoreProjectionMatrix();
	}

	private static void drawMoonsVanilla(MatrixStack matrices, BufferBuilder buffer,
										 ClientWorld world, float tickDelta, float skyAngle) {
		float fogStart = RenderSystem.getShaderFogStart();
		float fogEnd = RenderSystem.getShaderFogEnd();
		float[] fogColor = RenderSystem.getShaderFogColor();
		RenderSystem.setShaderFogStart(Float.MAX_VALUE);
		RenderSystem.setShaderFogEnd(Float.MAX_VALUE);

		RenderSystem.defaultBlendFunc();
		drawMoonsCore(matrices, buffer, world, tickDelta, skyAngle, false);

		RenderSystem.setShaderFogStart(fogStart);
		RenderSystem.setShaderFogEnd(fogEnd);
		RenderSystem.setShaderFogColor(fogColor[0], fogColor[1], fogColor[2], fogColor.length > 3 ? fogColor[3] : 1.0f);
	}

	private static void drawMoonsCore(MatrixStack matrices, BufferBuilder buffer,
									  ClientWorld world, float tickDelta, float skyAngle, boolean irisBoost) {
		float t = (float) ((world.getTime() + tickDelta) / 24000.0);
		float phobosAz = skyAngle * 360.0f + t * 360.0f * 4.0f;
		float deimosAz = skyAngle * 360.0f + t * 360.0f * 1.6f + 70.0f;

		float day = MathHelper.clamp(GalacticSkyRenderer.sunHeight(skyAngle) * 0.5f + 0.5f, 0.0f, 1.0f);
		int bright = irisBoost
				? 255
				: MathHelper.clamp((int) (210 + 45 * day), 180, 255);

		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
		drawMoon(matrices, buffer, TEX_PHOBOS, phobosAz, 38.0f, 9.0f, bright);
		drawMoon(matrices, buffer, TEX_DEIMOS, deimosAz, 46.0f, 5.5f, bright);

		// Earth as a morning/evening speck — stays near Sol (inner planet from Mars).
		float earthAz = skyAngle * 360.0f + 18.0f;
		float earthEl = 22.0f + 6.0f * MathHelper.sin(t * MathHelper.TAU);
		int earthBright = MathHelper.clamp((int) (200 + 40 * day), 170, 255);
		drawMoon(matrices, buffer, TEX_EARTH, earthAz, earthEl, EARTH_SIZE, earthBright);
	}

	static float sunsetFactor(float skyAngle) {
		float toSunset = Math.abs(skyAngle - 0.25f);
		float toSunrise = Math.abs(skyAngle - 0.75f);
		if (toSunset > 0.5f) toSunset = 1.0f - toSunset;
		if (toSunrise > 0.5f) toSunrise = 1.0f - toSunrise;
		float near = Math.min(toSunset, toSunrise);
		return MathHelper.clamp(1.0f - near / 0.09f, 0.0f, 1.0f);
	}

	private static void drawBlueSunsetAureole(MatrixStack matrices, BufferBuilder buffer, float skyAngle) {
		float sunset = sunsetFactor(skyAngle);
		if (sunset < 0.02f) return;

		float sunSize = Math.max(0.9f, 30.0f * PlanetSkyConfigs.MARS.sunSizeFactor());
		matrices.push();
		if (GalacticSkyRenderer.sunElevationDeg(skyAngle) <= 2.0f) {
			matrices.pop();
			return;
		}
		GalacticSkyRenderer.applySunArc(matrices, skyAngle);
		Matrix4f sunMat = matrices.peek().getPositionMatrix();

		RenderSystem.blendFuncSeparate(
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ZERO);
		RenderSystem.setShader(GameRenderer::getPositionTexProgram);
		RenderSystem.setShaderTexture(0, PlanetSkyConfig.VANILLA_SUN);

		for (int layer = 5; layer >= 1; layer--) {
			float lt = layer / 5.0f;
			float glow = sunSize * (1.4f + lt * 2.6f);
			float a = sunset * (0.28f * (1.0f - lt * 0.55f));
			RenderSystem.setShaderColor(0.35f, 0.62f, 1.0f, a);
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
			buffer.vertex(sunMat, -glow, 100.0f, -glow).texture(0.0f, 0.0f).next();
			buffer.vertex(sunMat, glow, 100.0f, -glow).texture(1.0f, 0.0f).next();
			buffer.vertex(sunMat, glow, 100.0f, glow).texture(1.0f, 1.0f).next();
			buffer.vertex(sunMat, -glow, 100.0f, glow).texture(0.0f, 1.0f).next();
			BufferRenderer.drawWithGlobalProgram(buffer.end());
		}
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		matrices.pop();
	}

	private static void drawMoon(MatrixStack matrices, BufferBuilder buffer, Identifier tex,
								 float azimuthDeg, float elevationDeg, float size, int bright) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f + azimuthDeg));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(elevationDeg));
		Matrix4f mat = matrices.peek().getPositionMatrix();
		RenderSystem.setShaderTexture(0, tex);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
		buffer.vertex(mat, -size, 100.0f, -size).texture(0.0f, 0.0f).color(bright, bright, bright, 255).next();
		buffer.vertex(mat, size, 100.0f, -size).texture(1.0f, 0.0f).color(bright, bright, bright, 255).next();
		buffer.vertex(mat, size, 100.0f, size).texture(1.0f, 1.0f).color(bright, bright, bright, 255).next();
		buffer.vertex(mat, -size, 100.0f, size).texture(0.0f, 1.0f).color(bright, bright, bright, 255).next();
		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
	}
}
