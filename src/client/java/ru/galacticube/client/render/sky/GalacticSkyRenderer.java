package ru.galacticube.client.render.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.VertexBuffer;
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
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;
import ru.galacticube.client.compat.IrisCompat;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.rocket.client.RocketAscentSky;

/**
 * Vacuum / thin-atmosphere sky: starfield, day–night sun arc, optional parent billboard.
 * <p>
 * Sun path matches vanilla {@code WorldRenderer}: yaw −90°, then pitch {@code skyAngle·360}
 * (east→zenith→west). Worlds without {@code fixed_time} get a real day/night cycle.
 * The sun is not drawn while below the horizon (avoids a bright disc underfoot in vacuum).
 * <p>
 * With Iris active, sky-pass sun is skipped and redrawn post-composite on the same arc
 * so bloom tracks our disc.
 */
public final class GalacticSkyRenderer implements DimensionRenderingRegistry.SkyRenderer {
	/** Peak noon elevation of the sun / parent above the horizon plane (degrees). */
	public static final float CELESTIAL_ELEVATION_DEG = 72.0f;

	/** {@code cos(skyAngle·2π)} — ≈1 noon, ≈0 sunrise/sunset, ≈−1 midnight. */
	public static float sunHeight(float skyAngle) {
		return MathHelper.cos(skyAngle * MathHelper.TAU);
	}

	/** Elevation in degrees for the primary star; negative = below horizon. */
	public static float sunElevationDeg(float skyAngle) {
		return sunHeight(skyAngle) * CELESTIAL_ELEVATION_DEG;
	}

	private static VertexBuffer sharedStarsBuffer;

	private final PlanetSkyConfig config;
	/** Optional coloured Proxima sky (null = classic black vacuum sky). */
	private final ProximaSkyStyle style;

	public GalacticSkyRenderer(PlanetSkyConfig config) {
		this(config, null);
	}

	public GalacticSkyRenderer(PlanetSkyConfig config, ProximaSkyStyle style) {
		this.config = config;
		this.style = style;
	}

	@Override
	public void render(WorldRenderContext context) {
		ClientWorld world = context.world();
		if (world == null) {
			return;
		}

		float tickDelta = context.tickDelta();
		MatrixStack matrices = context.matrixStack();
		Matrix4f projection = context.projectionMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		float skyAngle = world.getSkyAngle(tickDelta);
		float sunH = sunHeight(skyAngle);
		float sunElev = sunElevationDeg(skyAngle);
		// 1 at noon → 0 at night (for atmosphere / star fade)
		float dayFactor = MathHelper.clamp(sunH * 0.5f + 0.5f, 0.0f, 1.0f);
		boolean sunUp = sunElev > 2.0f;

		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		// Opaque sky fill first (blend off) so atmosphere colors aren't washed to black
		RenderSystem.disableBlend();

		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		Matrix4f skyMat = matrices.peek().getPositionMatrix();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		float storm = 0.0f;
		boolean warn = false;
		boolean venus = world.getRegistryKey().equals(ru.galacticube.content.GCDimensions.VENUS_WORLD);
		boolean titan = world.getRegistryKey().equals(ru.galacticube.content.GCDimensions.TITAN_WORLD);
		boolean mars = world.getRegistryKey().equals(ru.galacticube.content.GCDimensions.MARS_WORLD);
		DayCycleSkyColors.Palette atmo = (style == null && !venus && !titan && !mars)
				? DayCycleSkyColors.atmosphereFor(world.getRegistryKey().getValue().getPath())
				: null;
		if (world.getRegistryKey().equals(ru.galacticube.content.GCDimensions.MERCURY_WORLD)) {
			storm = ru.galacticube.client.render.weather.MercurySolarStormClientState.getVisualStrength();
			warn = ru.galacticube.client.render.weather.MercurySolarStormClientState.isWarning();
		}
		float flare = 0.0f;
		if (style != null && style.flareWorld()) {
			flare = ru.galacticube.client.render.weather.ProximaFlareClientState.getVisualStrength();
		}
		// Atmosphere: full day-cycle palette (dawn / day / dusk / night). Vacuum stays black.
		if (style != null) {
			float t = MathHelper.clamp(flare, 0.0f, 1.0f);
			float br = MathHelper.lerp(t, style.sky()[0], style.flareSky()[0]);
			float bg = MathHelper.lerp(t, style.sky()[1], style.flareSky()[1]);
			float bb = MathHelper.lerp(t, style.sky()[2], style.flareSky()[2]);
			DayCycleSkyColors.Rgb c = DayCycleSkyColors.sampleTinted(skyAngle, br, bg, bb);
			drawColoredSkyBox(buffer, skyMat, 100.0f, c.r(), c.g(), c.b());
		} else if (venus) {
			DayCycleSkyColors.Rgb c = DayCycleSkyColors.VENUS.sample(skyAngle);
			drawColoredSkyBox(buffer, skyMat, 100.0f, c.r(), c.g(), c.b());
		} else if (titan) {
			DayCycleSkyColors.Rgb c = DayCycleSkyColors.TITAN.sample(skyAngle);
			drawColoredSkyBox(buffer, skyMat, 100.0f, c.r(), c.g(), c.b());
		} else if (mars) {
			DayCycleSkyColors.Rgb c = DayCycleSkyColors.MARS.sample(skyAngle);
			drawColoredSkyBox(buffer, skyMat, 100.0f, c.r(), c.g(), c.b());
		} else if (storm > 0.02f) {
			float sr = warn ? 0.95f * storm : 1.0f * storm;
			float sg = warn ? 0.42f * storm : 0.55f * storm;
			float sb = warn ? 0.06f * storm : 0.12f * storm;
			DayCycleSkyColors.Rgb c = DayCycleSkyColors.sampleTinted(skyAngle, sr, sg, sb);
			drawColoredSkyBox(buffer, skyMat, 100.0f, c.r(), c.g(), c.b());
		} else if (atmo != null) {
			// Thin-atmosphere / habitable worlds get their own dawn/day/dusk/night palette.
			DayCycleSkyColors.Rgb c = atmo.sample(skyAngle);
			drawColoredSkyBox(buffer, skyMat, 100.0f, c.r(), c.g(), c.b());
		} else {
			// Airless worlds (Moon, Mercury, Io, Europa, …) keep a black vacuum sky.
			drawBlackSkyBox(buffer, skyMat, 100.0f);
		}
		BufferRenderer.drawWithGlobalProgram(buffer.end());

		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ZERO);

		// Stars — brighter at night; hidden under thick Venus/Titan haze by day
		matrices.push();
		float starA;
		if (venus || titan) {
			starA = MathHelper.clamp(1.0f - dayFactor, 0.0f, 0.85f);
		} else if (mars) {
			// Daytime Mars: almost no stars (dusty air). Night: clear starfield.
			starA = MathHelper.lerp(dayFactor, 1.0f, 0.05f);
		} else if (storm > 0.02f) {
			starA = MathHelper.clamp(1.0f - storm * 0.85f, 0.15f, 1.0f);
		} else if (atmo != null) {
			// Atmosphere scatters out most daytime stars; full starfield at night.
			starA = MathHelper.lerp(dayFactor, 1.0f, 0.12f);
		} else {
			starA = MathHelper.lerp(dayFactor, 1.0f, 0.55f);
		}
		if (style != null) {
			starA = style.starDim() * (1.0f - 0.8f * MathHelper.clamp(flare, 0.0f, 1.0f))
					* MathHelper.lerp(dayFactor, 1.0f, 0.55f);
		}
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, starA);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(skyAngle * 360.0f));
		ensureStars();
		if (sharedStarsBuffer != null) {
			ShaderProgram position = GameRenderer.getPositionProgram();
			sharedStarsBuffer.bind();
			sharedStarsBuffer.draw(matrices.peek().getPositionMatrix(), projection, position);
			VertexBuffer.unbind();
		}
		matrices.pop();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

		// Iris: skip custom sun/parent — shader bloom uses vanilla celestial angle; our disc
		// sits elsewhere and reads as a detached glow/"second sun".
		boolean iris = IrisCompat.isShaderPackInUse();
		if (!iris) {
			// Sun + companions: vanilla sun.png / sun_white.png have OPAQUE black corners.
			// Must use additive blend (like vanilla WorldRenderer) or those corners paint black squares.
			RenderSystem.blendFuncSeparate(
					com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
					com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE,
					com.mojang.blaze3d.platform.GlStateManager.SrcFactor.ONE,
					com.mojang.blaze3d.platform.GlStateManager.DstFactor.ZERO);
			if (sunUp) {
				matrices.push();
				float sunB = MathHelper.clamp(config.sunBrightness(), 0.05f, 1.0f);
				float sunR = config.sunR();
				float sunG = config.sunG();
				float sunBl = config.sunB();
				if (style != null) {
					sunR = style.sun()[0];
					sunG = style.sun()[1];
					sunBl = style.sun()[2];
				}
				// Same arc as vanilla / Iris — NOT skyAngle on Y (that orbits the horizon).
				applySunArc(matrices, skyAngle);
				Matrix4f sunMat = matrices.peek().getPositionMatrix();
				// 1.0 = Earth; floor keeps ultra-distant (e.g. 92 AU) as a visible star speck
				float sunSize = Math.max(0.9f, 30.0f * config.sunSizeFactor());
				// Prefer config texture. Baked RED_DWARF already has color — don't replace with WHITE.
				Identifier sunTex = config.sunTexture();
				if (!sunTex.equals(PlanetSkyConfig.RED_DWARF_SUN)
						&& style != null && (sunG < 0.85f || sunBl < 0.85f)) {
					sunTex = PlanetSkyConfig.WHITE_SUN;
				}
				RenderSystem.setShader(GameRenderer::getPositionTexProgram);
				RenderSystem.setShaderTexture(0, sunTex);
				boolean bakedRed = sunTex.equals(PlanetSkyConfig.RED_DWARF_SUN);
				// Baked red PNG already has M-dwarf color — don't multiply style tint again.
				float drawR = bakedRed ? sunB : sunR * sunB;
				float drawG = bakedRed ? sunB : sunG * sunB;
				float drawBl = bakedRed ? sunB : sunBl * sunB;

				// Venus: soft yellow-orange bloom through the sulfuric haze
				if (venus) {
					for (int layer = 4; layer >= 1; layer--) {
						float t = layer / 4.0f;
						float glow = sunSize * (1.35f + t * 1.8f);
						float a = 0.22f * (1.0f - t * 0.55f) * dayFactor;
						RenderSystem.setShaderColor(drawR, drawG * 0.95f, drawBl * 0.85f, a);
						buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
						buffer.vertex(sunMat, -glow, 100.0f, -glow).texture(0.0f, 0.0f).next();
						buffer.vertex(sunMat, glow, 100.0f, -glow).texture(1.0f, 0.0f).next();
						buffer.vertex(sunMat, glow, 100.0f, glow).texture(1.0f, 1.0f).next();
						buffer.vertex(sunMat, -glow, 100.0f, glow).texture(0.0f, 1.0f).next();
						BufferRenderer.drawWithGlobalProgram(buffer.end());
					}
				}

				RenderSystem.setShaderColor(drawR, drawG, drawBl, 1.0f);
				buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
				buffer.vertex(sunMat, -sunSize, 100.0f, -sunSize).texture(0.0f, 0.0f).next();
				buffer.vertex(sunMat, sunSize, 100.0f, -sunSize).texture(1.0f, 0.0f).next();
				buffer.vertex(sunMat, sunSize, 100.0f, sunSize).texture(1.0f, 1.0f).next();
				buffer.vertex(sunMat, -sunSize, 100.0f, sunSize).texture(0.0f, 1.0f).next();
				BufferRenderer.drawWithGlobalProgram(buffer.end());
				RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
				matrices.pop();
			}

			// Companion stars — same day-cycle arc as the primary (+ azimuth/elevation offsets)
			if (style != null && sunUp) {
				for (ProximaSkyStyle.ExtraStar es : style.extraStars()) {
					matrices.push();
					RenderSystem.setShaderColor(es.r(), es.g(), es.b(), 1.0f);
					applySunArc(matrices, skyAngle);
					matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(es.azimuthDeg()));
					matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(es.elevationDeg() - CELESTIAL_ELEVATION_DEG));
					Matrix4f starMat = matrices.peek().getPositionMatrix();
					float sz = es.size();
					RenderSystem.setShader(GameRenderer::getPositionTexProgram);
					RenderSystem.setShaderTexture(0, PlanetSkyConfig.VANILLA_SUN);
					buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
					buffer.vertex(starMat, -sz, 100.0f, -sz).texture(0.0f, 0.0f).next();
					buffer.vertex(starMat, sz, 100.0f, -sz).texture(1.0f, 0.0f).next();
					buffer.vertex(starMat, sz, 100.0f, sz).texture(1.0f, 1.0f).next();
					buffer.vertex(starMat, -sz, 100.0f, sz).texture(0.0f, 1.0f).next();
					BufferRenderer.drawWithGlobalProgram(buffer.end());
					matrices.pop();
				}
				RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
			}
			RenderSystem.defaultBlendFunc();

			// Parent body — opaque square GUI texture (not additive; stars used additive blend above)
			if (sunUp) {
				config.earthBillboardTexture().ifPresent(parentTex -> {
					float parentSize = 40.0f;
					if (config.earthBillboardRadius() > 1e-4f) {
						parentSize = Math.max(22.0f, Math.min(55.0f, config.earthBillboardRadius() * 320.0f));
					}
					RenderSystem.defaultBlendFunc();
					matrices.push();
					RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
					applySunArc(matrices, skyAngle);
					matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(55.0f));
					matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-8.0f));
					Matrix4f parentMat = matrices.peek().getPositionMatrix();
					RenderSystem.setShader(GameRenderer::getPositionTexProgram);
					RenderSystem.setShaderTexture(0, parentTex);
					buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
					buffer.vertex(parentMat, -parentSize, 100.0f, -parentSize).texture(0.0f, 0.0f).next();
					buffer.vertex(parentMat, parentSize, 100.0f, -parentSize).texture(1.0f, 0.0f).next();
					buffer.vertex(parentMat, parentSize, 100.0f, parentSize).texture(1.0f, 1.0f).next();
					buffer.vertex(parentMat, -parentSize, 100.0f, parentSize).texture(0.0f, 1.0f).next();
					BufferRenderer.drawWithGlobalProgram(buffer.end());
					matrices.pop();
				});
			}

			// Neighbor planets (Ceres→Mars/Jupiter, Venus→Mercury near Sol, …)
			RenderSystem.defaultBlendFunc();
			drawNeighborBodies(matrices, buffer, world, skyAngle, false);
		} else {
			RenderSystem.defaultBlendFunc();
		}

		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
	}

	/**
	 * Iris post-composite: sun + parent planet + binary companions for the current world.
	 * Sky-pass billboards go black under deferred shading — same fix as Mars moons / ascent.
	 * Mars keeps its dedicated {@link MarsVacuumSkyRenderer#renderIrisMoons} path.
	 */
	public static void renderIrisCelestials(Camera camera, Matrix4f projection, float tickDelta) {
		if (!IrisCompat.isShaderPackInUse()) return;
		if (RocketAscentSky.isAscending()) return;
		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		if (world == null || camera == null || projection == null) return;
		// Mars: sun + Phobos/Deimos drawn in MarsVacuumSkyRenderer.renderIrisMoons
		if (world.getRegistryKey().equals(GCDimensions.MARS_WORLD)) return;

		var entry = SkyCelestialRegistry.get(world.getRegistryKey());
		if (entry.isEmpty()) return;
		PlanetSkyConfig config = entry.get().config();
		ProximaSkyStyle style = entry.get().style();

		float skyAngle = world.getSkyAngle(tickDelta);
		MatrixStack matrices = new MatrixStack();
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));

		RenderSystem.backupProjectionMatrix();
		RenderSystem.setProjectionMatrix(projection, com.mojang.blaze3d.systems.VertexSorter.BY_DISTANCE);
		// Depth ON, writes OFF: terrain already in the buffer occludes sun/companions
		// (without this, LAST-pass billboards paint over blocks).
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.enableBlend();

		float fogStart = RenderSystem.getShaderFogStart();
		float fogEnd = RenderSystem.getShaderFogEnd();
		float[] fogColor = RenderSystem.getShaderFogColor();
		RenderSystem.setShaderFogStart(Float.MAX_VALUE);
		RenderSystem.setShaderFogEnd(Float.MAX_VALUE);

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();

		float sunR = config.sunR();
		float sunG = config.sunG();
		float sunBl = config.sunB();
		if (style != null) {
			sunR = style.sun()[0];
			sunG = style.sun()[1];
			sunBl = style.sun()[2];
		}
		drawIrisSunTinted(matrices, buffer, skyAngle, config, sunR, sunG, sunBl);

		if (style != null) {
			for (ProximaSkyStyle.ExtraStar es : style.extraStars()) {
				drawIrisCompanionStar(matrices, buffer, skyAngle, es);
			}
		}

		config.earthBillboardTexture().ifPresent(parentTex ->
				drawIrisParent(matrices, buffer, skyAngle, config, parentTex));

		drawNeighborBodies(matrices, buffer, world, skyAngle, true);

		RenderSystem.setShaderFogStart(fogStart);
		RenderSystem.setShaderFogEnd(fogEnd);
		RenderSystem.setShaderFogColor(fogColor[0], fogColor[1], fogColor[2], fogColor.length > 3 ? fogColor[3] : 1.0f);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
		RenderSystem.enableDepthTest();
		RenderSystem.restoreProjectionMatrix();
	}

	/**
	 * Iris post-composite sun using <b>vanilla</b> celestial rotation so shader bloom
	 * lines up with the disc (our custom elevation caused a detached glow / missing sun).
	 * Caller supplies camera-relative {@code matrices} already set up like ascent sky.
	 */
	public static void drawIrisSun(MatrixStack matrices, BufferBuilder buffer,
								   float skyAngle, PlanetSkyConfig config) {
		if (config == null) return;
		drawIrisSunTinted(matrices, buffer, skyAngle, config, config.sunR(), config.sunG(), config.sunB());
	}

	/** Vanilla / Iris sun arc: fixed east–west plane, pitch follows day cycle. */
	public static void applySunArc(MatrixStack matrices, float skyAngle) {
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(skyAngle * 360.0f));
	}

	private static void drawIrisSunTinted(MatrixStack matrices, BufferBuilder buffer,
										  float skyAngle, PlanetSkyConfig config,
										  float sunR, float sunG, float sunBl) {
		matrices.push();
		applySunArc(matrices, skyAngle);
		Matrix4f sunMat = matrices.peek().getPositionMatrix();

		float sunB = MathHelper.clamp(config.sunBrightness(), 0.05f, 1.0f);
		float sunSize = Math.max(0.9f, 30.0f * config.sunSizeFactor());
		boolean redDwarf = sunG < 0.85f || sunBl < 0.85f
				|| config.sunTexture().equals(PlanetSkyConfig.RED_DWARF_SUN);

		// Keep caller's depth test ON so mountains/blocks occlude the sun (sky depth is 1.0).
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.setShader(GameRenderer::getPositionTexProgram);
		// ONE pass only — same as vanilla WorldRenderer / Mars Sol. No haze/glow circles
		// (those always read as a hard ring under Iris bloom).
		RenderSystem.blendFuncSeparate(
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ZERO);
		if (redDwarf) {
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
			RenderSystem.setShaderTexture(0, PlanetSkyConfig.RED_DWARF_SUN);
		} else {
			RenderSystem.setShaderColor(sunR * sunB, sunG * sunB, sunBl * sunB, 1.0f);
			RenderSystem.setShaderTexture(0, config.sunTexture());
		}
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
		buffer.vertex(sunMat, -sunSize, 100.0f, -sunSize).texture(0.0f, 0.0f).next();
		buffer.vertex(sunMat, sunSize, 100.0f, -sunSize).texture(1.0f, 0.0f).next();
		buffer.vertex(sunMat, sunSize, 100.0f, sunSize).texture(1.0f, 1.0f).next();
		buffer.vertex(sunMat, -sunSize, 100.0f, sunSize).texture(0.0f, 1.0f).next();
		BufferRenderer.drawWithGlobalProgram(buffer.end());

		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.defaultBlendFunc();
		matrices.pop();
	}

	private static void drawIrisCompanionStar(MatrixStack matrices, BufferBuilder buffer,
											  float skyAngle, ProximaSkyStyle.ExtraStar es) {
		matrices.push();
		RenderSystem.blendFuncSeparate(
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.SrcFactor.ONE,
				com.mojang.blaze3d.platform.GlStateManager.DstFactor.ZERO);
		RenderSystem.setShaderColor(es.r(), es.g(), es.b(), 1.0f);
		applySunArc(matrices, skyAngle);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(es.azimuthDeg()));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(es.elevationDeg() - CELESTIAL_ELEVATION_DEG));
		Matrix4f starMat = matrices.peek().getPositionMatrix();
		float sz = es.size();
		RenderSystem.setShader(GameRenderer::getPositionTexProgram);
		RenderSystem.setShaderTexture(0, PlanetSkyConfig.VANILLA_SUN);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
		buffer.vertex(starMat, -sz, 100.0f, -sz).texture(0.0f, 0.0f).next();
		buffer.vertex(starMat, sz, 100.0f, -sz).texture(1.0f, 0.0f).next();
		buffer.vertex(starMat, sz, 100.0f, sz).texture(1.0f, 1.0f).next();
		buffer.vertex(starMat, -sz, 100.0f, sz).texture(0.0f, 1.0f).next();
		BufferRenderer.drawWithGlobalProgram(buffer.end());
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.defaultBlendFunc();
		matrices.pop();
	}

	/**
	 * Heliocentric neighbors on the same ecliptic arc as Sol (phase = elongation).
	 * Mars from Ceres stays near the sun; Jupiter near opposition rises when Sol sets.
	 */
	private static void drawNeighborBodies(MatrixStack matrices, BufferBuilder buffer,
			ClientWorld world, float skyAngle, boolean irisBoost) {
		var bodies = SkyNeighborBodies.forWorld(world.getRegistryKey());
		if (bodies.isEmpty()) return;

		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);

		for (SkyNeighborBodies.Body body : bodies) {
			float phase = skyAngle + body.elongationDeg() / 360.0f;
			float elev = sunElevationDeg(phase);
			if (elev <= 2.0f) continue; // below horizon — not a Ceres-orbiting moon

			float day = MathHelper.clamp(sunHeight(phase) * 0.5f + 0.5f, 0.0f, 1.0f);
			int bright = irisBoost
					? 255
					: MathHelper.clamp((int) (190 + 65 * day), 160, 255);

			matrices.push();
			// Same east→west ecliptic as the sun, shifted by elongation (heliocentric layout)
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f));
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(phase * 360.0f));
			if (Math.abs(body.eclipticLatDeg()) > 1e-3f) {
				matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(body.eclipticLatDeg()));
			}
			Matrix4f mat = matrices.peek().getPositionMatrix();
			float size = body.size();
			RenderSystem.setShaderTexture(0, body.texture());
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
			buffer.vertex(mat, -size, 100.0f, -size).texture(0.0f, 0.0f).color(bright, bright, bright, 255).next();
			buffer.vertex(mat, size, 100.0f, -size).texture(1.0f, 0.0f).color(bright, bright, bright, 255).next();
			buffer.vertex(mat, size, 100.0f, size).texture(1.0f, 1.0f).color(bright, bright, bright, 255).next();
			buffer.vertex(mat, -size, 100.0f, size).texture(0.0f, 1.0f).color(bright, bright, bright, 255).next();
			BufferRenderer.drawWithGlobalProgram(buffer.end());
			matrices.pop();
		}
	}

	private static void drawIrisParent(MatrixStack matrices, BufferBuilder buffer,
									   float skyAngle, PlanetSkyConfig config, Identifier parentTex) {
		if (sunElevationDeg(skyAngle) <= 2.0f) return;

		float parentSize = 40.0f;
		if (config.earthBillboardRadius() > 1e-4f) {
			parentSize = Math.max(22.0f, Math.min(55.0f, config.earthBillboardRadius() * 320.0f));
		}
		matrices.push();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		applySunArc(matrices, skyAngle);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(55.0f));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-8.0f));
		Matrix4f parentMat = matrices.peek().getPositionMatrix();
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
		RenderSystem.setShaderTexture(0, parentTex);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
		buffer.vertex(parentMat, -parentSize, 100.0f, -parentSize).texture(0.0f, 0.0f).color(255, 255, 255, 255).next();
		buffer.vertex(parentMat, parentSize, 100.0f, -parentSize).texture(1.0f, 0.0f).color(255, 255, 255, 255).next();
		buffer.vertex(parentMat, parentSize, 100.0f, parentSize).texture(1.0f, 1.0f).color(255, 255, 255, 255).next();
		buffer.vertex(parentMat, -parentSize, 100.0f, parentSize).texture(0.0f, 1.0f).color(255, 255, 255, 255).next();
		BufferRenderer.drawWithGlobalProgram(buffer.end());
		matrices.pop();
	}

	private static void drawBlackSkyBox(BufferBuilder buffer, Matrix4f mat, float r) {
		drawColoredSkyBox(buffer, mat, r, 0f, 0f, 0f);
	}

	private static void drawColoredSkyBox(BufferBuilder buffer, Matrix4f mat, float r,
										  float red, float green, float blue) {
		int R = MathHelper.clamp((int) (red * 255), 0, 255);
		int G = MathHelper.clamp((int) (green * 255), 0, 255);
		int B = MathHelper.clamp((int) (blue * 255), 0, 255);
		quadRgb(buffer, mat, -r, r, -r, r, r, -r, r, r, r, -r, r, r, R, G, B);
		quadRgb(buffer, mat, -r, -r, r, r, -r, r, r, -r, -r, -r, -r, -r, R, G, B);
		quadRgb(buffer, mat, -r, -r, -r, -r, -r, r, -r, r, r, -r, r, -r, R, G, B);
		quadRgb(buffer, mat, r, -r, r, r, -r, -r, r, r, -r, r, r, r, R, G, B);
		quadRgb(buffer, mat, -r, r, r, r, r, r, r, -r, r, -r, -r, r, R, G, B);
		quadRgb(buffer, mat, -r, -r, -r, r, -r, -r, r, r, -r, -r, r, -r, R, G, B);
	}

	private static void quadRgb(BufferBuilder buffer, Matrix4f mat,
	                            float x0, float y0, float z0,
	                            float x1, float y1, float z1,
	                            float x2, float y2, float z2,
	                            float x3, float y3, float z3, int R, int G, int B) {
		buffer.vertex(mat, x0, y0, z0).color(R, G, B, 255).next();
		buffer.vertex(mat, x1, y1, z1).color(R, G, B, 255).next();
		buffer.vertex(mat, x2, y2, z2).color(R, G, B, 255).next();
		buffer.vertex(mat, x3, y3, z3).color(R, G, B, 255).next();
	}

	private static void ensureStars() {
		if (sharedStarsBuffer != null) {
			return;
		}
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		RenderSystem.setShader(GameRenderer::getPositionProgram);
		sharedStarsBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
		BufferBuilder.BuiltBuffer built = buildVanillaStars(buffer);
		sharedStarsBuffer.bind();
		sharedStarsBuffer.upload(built);
		VertexBuffer.unbind();
	}

	private static BufferBuilder.BuiltBuffer buildVanillaStars(BufferBuilder buffer) {
		Random random = Random.create(10842L);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
		for (int i = 0; i < 1500; ++i) {
			double d = random.nextFloat() * 2.0f - 1.0f;
			double e = random.nextFloat() * 2.0f - 1.0f;
			double f = random.nextFloat() * 2.0f - 1.0f;
			double g = 0.15f + random.nextFloat() * 0.1f;
			double h = d * d + e * e + f * f;
			if (!(h < 1.0) || !(h > 0.01)) {
				continue;
			}
			h = 1.0 / Math.sqrt(h);
			double j = (d *= h) * 100.0;
			double k = (e *= h) * 100.0;
			double l = (f *= h) * 100.0;
			double m = Math.atan2(d, f);
			double n = Math.sin(m);
			double o = Math.cos(m);
			double p = Math.atan2(Math.sqrt(d * d + f * f), e);
			double q = Math.sin(p);
			double r = Math.cos(p);
			double s = random.nextDouble() * Math.PI * 2.0;
			double t = Math.sin(s);
			double u = Math.cos(s);
			for (int v = 0; v < 4; ++v) {
				double x = (double) ((v & 2) - 1) * g;
				double y = (double) ((v + 1 & 2) - 1) * g;
				double aa = x * u - y * t;
				double ab = y * u + x * t;
				double ad = aa * q;
				double ae = -aa * r;
				double af = ae * n - ab * o;
				double ag = ad;
				double ah = ab * n + ae * o;
				buffer.vertex(j + af, k + ag, l + ah).next();
			}
		}
		return buffer.end();
	}
}
