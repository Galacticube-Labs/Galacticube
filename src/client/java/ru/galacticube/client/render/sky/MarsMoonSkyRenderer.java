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
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.client.compat.IrisCompat;
import ru.galacticube.content.GCDimensions;

/**
 * Phobos / Deimos vacuum sky: Mars parent (via {@link GalacticSkyRenderer})
 * plus the sibling moon billboard so each Mars moon can see the other.
 */
public final class MarsMoonSkyRenderer implements DimensionRenderingRegistry.SkyRenderer {
	private static final Identifier TEX_PHOBOS = GalacticubeMod.id("textures/gui/phobos.png");
	private static final Identifier TEX_DEIMOS = GalacticubeMod.id("textures/gui/deimos.png");

	private final GalacticSkyRenderer vacuum;
	private final Identifier siblingTex;
	/** Angular size of the sibling disk (degrees-ish, same units as Mars moon billboards). */
	private final float siblingSize;
	private final float siblingAzimuthRate;
	private final float siblingAzimuthBias;
	private final float siblingElevation;

	/** From Phobos: large Mars already drawn; Deimos is a smaller distant rock. */
	public static final MarsMoonSkyRenderer PHOBOS = new MarsMoonSkyRenderer(
			PlanetSkyConfigs.PHOBOS, TEX_DEIMOS,
			4.2f, 1.6f, 95.0f, 34.0f);

	/** From Deimos: large Mars already drawn; Phobos is closer / larger. */
	public static final MarsMoonSkyRenderer DEIMOS = new MarsMoonSkyRenderer(
			PlanetSkyConfigs.DEIMOS, TEX_PHOBOS,
			6.5f, 4.0f, -40.0f, 28.0f);

	private MarsMoonSkyRenderer(PlanetSkyConfig config, Identifier siblingTex,
								float siblingSize, float siblingAzimuthRate,
								float siblingAzimuthBias, float siblingElevation) {
		this.vacuum = new GalacticSkyRenderer(config);
		this.siblingTex = siblingTex;
		this.siblingSize = siblingSize;
		this.siblingAzimuthRate = siblingAzimuthRate;
		this.siblingAzimuthBias = siblingAzimuthBias;
		this.siblingElevation = siblingElevation;
	}

	@Override
	public void render(WorldRenderContext context) {
		vacuum.render(context);

		ClientWorld world = context.world();
		if (world == null) return;
		// Iris: sky-pass textures go black — sibling drawn in {@link #renderIrisSibling}
		if (IrisCompat.isShaderPackInUse()) return;

		float tickDelta = context.tickDelta();
		float skyAngle = world.getSkyAngle(tickDelta);
		MatrixStack matrices = context.matrixStack();
		BufferBuilder buffer = Tessellator.getInstance().getBuffer();

		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		float fogStart = RenderSystem.getShaderFogStart();
		float fogEnd = RenderSystem.getShaderFogEnd();
		float[] fogColor = RenderSystem.getShaderFogColor();
		RenderSystem.setShaderFogStart(Float.MAX_VALUE);
		RenderSystem.setShaderFogEnd(Float.MAX_VALUE);

		drawSibling(matrices, buffer, world, tickDelta, skyAngle, false);

		RenderSystem.setShaderFogStart(fogStart);
		RenderSystem.setShaderFogEnd(fogEnd);
		RenderSystem.setShaderFogColor(fogColor[0], fogColor[1], fogColor[2], fogColor.length > 3 ? fogColor[3] : 1.0f);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
	}

	/**
	 * Iris post-composite: sibling moon for Phobos/Deimos
	 * (parent Mars + sun already handled by {@link GalacticSkyRenderer#renderIrisCelestials}).
	 */
	public static void renderIrisSibling(Camera camera, Matrix4f projection, float tickDelta) {
		if (!IrisCompat.isShaderPackInUse()) return;
		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		if (world == null || camera == null || projection == null) return;

		MarsMoonSkyRenderer self = forWorld(world.getRegistryKey());
		if (self == null) return;

		float skyAngle = world.getSkyAngle(tickDelta);
		MatrixStack matrices = new MatrixStack();
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));

		RenderSystem.backupProjectionMatrix();
		RenderSystem.setProjectionMatrix(projection, com.mojang.blaze3d.systems.VertexSorter.BY_DISTANCE);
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
		self.drawSibling(matrices, buffer, world, tickDelta, skyAngle, true);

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

	private static MarsMoonSkyRenderer forWorld(RegistryKey<World> key) {
		if (key.equals(GCDimensions.PHOBOS_WORLD)) return PHOBOS;
		if (key.equals(GCDimensions.DEIMOS_WORLD)) return DEIMOS;
		return null;
	}

	private void drawSibling(MatrixStack matrices, BufferBuilder buffer,
							 ClientWorld world, float tickDelta, float skyAngle, boolean irisBoost) {
		float t = (float) ((world.getTime() + tickDelta) / 24000.0);
		float az = skyAngle * 360.0f + t * 360.0f * siblingAzimuthRate + siblingAzimuthBias;
		float day = MathHelper.clamp(GalacticSkyRenderer.sunHeight(skyAngle) * 0.5f + 0.5f, 0.0f, 1.0f);
		int bright = irisBoost
				? 255
				: MathHelper.clamp((int) (205 + 50 * day), 175, 255);

		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f + az));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(siblingElevation));
		Matrix4f mat = matrices.peek().getPositionMatrix();
		float size = siblingSize;
		RenderSystem.setShaderTexture(0, siblingTex);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
		buffer.vertex(mat, -size, 100.0f, -size).texture(0.0f, 0.0f).color(bright, bright, bright, 255).next();
		buffer.vertex(mat, size, 100.0f, -size).texture(1.0f, 0.0f).color(bright, bright, bright, 255).next();
		buffer.vertex(mat, size, 100.0f, size).texture(1.0f, 1.0f).color(bright, bright, bright, 255).next();
		buffer.vertex(mat, -size, 100.0f, size).texture(0.0f, 1.0f).color(bright, bright, bright, 255).next();
		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
	}
}
