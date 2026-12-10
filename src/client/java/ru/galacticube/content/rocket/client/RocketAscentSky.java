package ru.galacticube.content.rocket.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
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
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.client.compat.IrisCompat;
import ru.galacticube.client.render.sky.PlanetSkyConfig;
import ru.galacticube.client.render.sky.ProximaSkyStyle;
import ru.galacticube.content.GCDimensions;

/**
 * Rocket ascent sky: fade departure sky → vacuum, stars, body underfoot.
 * Off-world launches must NEVER use Earth-blue or Earth disc.
 * <p>
 * Iris ignores vanilla {@code renderSky}; we draw the same 3D sky in
 * {@link #renderIrisAscentSky3D} (WorldRenderEvents.LAST). HUD only darkens — no 2D stars.
 */
public final class RocketAscentSky {
	private static final Identifier EARTH = GalacticubeMod.id("textures/gui/planet_earth.png");
	private static final Identifier FALLBACK_BODY = GalacticubeMod.id("textures/gui/planet_moon.png");

	/** Must match {@code LunarRocketBlockEntity.LAUNCH_FLIGHT_TICKS}. */
	public static final int FLIGHT_TICKS = 20 * 18;

	/** Defaults = vacuum (NOT Earth blue) until latch. */
	private static float homeR = 0.02f, homeG = 0.02f, homeB = 0.05f;
	private static boolean homeCaptured = false;
	private static boolean homeIsEarthAtmosphere = false;
	private static Identifier homePlanetTex = FALLBACK_BODY;
	/** Parent gas giant / Earth disc (moons); null = no parent in the sky. */
	private static Identifier homeParentTex = null;
	private static float homeParentSize = 40.0f;
	/** Companion suns (α Cen / Proxima); null = single-star vacuum ascent. */
	private static ProximaSkyStyle homeStyle = null;
	/** Host-star disk tint / size / texture for this departure. */
	private static float homeStarR = 1.0f, homeStarG = 0.95f, homeStarB = 0.78f;
	private static float homeStarSize = 30.0f;
	private static Identifier homeStarTex = PlanetSkyConfig.VANILLA_SUN;

	private RocketAscentSky() {}

	public static boolean isAscending() {
		return FlyingRocketRenderer.isFlying();
	}

	public static boolean isEarthAscent() {
		ensureHomeSky();
		return homeIsEarthAtmosphere;
	}

	/** 0 = launch pad, 1 = space / map. */
	public static float progress(float tickDelta) {
		int ticks = FlyingRocketRenderer.getFlightTicksRemaining();
		if (ticks < 0) return 1.0f; // IN_SPACE
		if (ticks <= 0) return 0.0f;
		float t = 1.0f - (ticks - tickDelta) / (float) FLIGHT_TICKS;
		return MathHelper.clamp(t, 0.0f, 1.0f);
	}

	/**
	 * Space blackness factor.
	 * Earth: linger atmosphere then black.
	 * Other worlds: go dark immediately (no blue phase).
	 */
	public static float spaceFactor(float tickDelta) {
		ensureHomeSky();
		float p = progress(tickDelta);
		if (homeIsEarthAtmosphere) {
			return MathHelper.clamp((p - 0.12f) / 0.55f, 0.0f, 1.0f);
		}
		return MathHelper.clamp(p / 0.40f, 0.0f, 1.0f);
	}

	/** Called when a new ascent starts so we never keep Earth's disc from a previous flight. */
	public static void onDepartureWorldChanged() {
		homeCaptured = false;
	}

	public static void ensureHomeSky() {
		if (!isAscending()) {
			homeCaptured = false;
			homeIsEarthAtmosphere = false;
			homeR = 0.02f;
			homeG = 0.02f;
			homeB = 0.05f;
			homePlanetTex = FALLBACK_BODY;
			homeParentTex = null;
			homeParentSize = 40.0f;
			homeStyle = null;
			homeStarR = 1.0f;
			homeStarG = 0.95f;
			homeStarB = 0.78f;
			homeStarSize = 30.0f;
			homeStarTex = PlanetSkyConfig.VANILLA_SUN;
			return;
		}
		if (homeCaptured) return;

		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		RegistryKey<World> departure = FlyingRocketRenderer.getDepartureWorld();
		if (departure == null && world != null) {
			departure = world.getRegistryKey();
		}

		float[] rgb = skyRgbForWorldKey(departure);
		homeR = rgb[0];
		homeG = rgb[1];
		homeB = rgb[2];
		homeIsEarthAtmosphere = departure != null && departure.equals(World.OVERWORLD);
		homePlanetTex = planetTextureForWorldKey(departure);
		homeParentTex = parentTextureForWorldKey(departure);
		homeParentSize = parentSizeForWorldKey(departure);
		homeStyle = styleForWorldKey(departure);
		float[] star = hostStarForWorldKey(departure);
		homeStarR = star[0];
		homeStarG = star[1];
		homeStarB = star[2];
		homeStarSize = star[3];
		homeStarTex = hostStarTextureForWorldKey(departure);
		homeCaptured = true;
	}

	public static float[] skyRgbForWorld(ClientWorld world) {
		return skyRgbForWorldKey(world != null ? world.getRegistryKey() : null);
	}

	public static float[] skyRgbForWorldKey(RegistryKey<World> key) {
		if (key == null) {
			return new float[]{0.02f, 0.02f, 0.05f};
		}
		if (key.equals(World.OVERWORLD)) {
			return new float[]{0.45f, 0.65f, 0.95f};
		}
		if (key.equals(GCDimensions.VENUS_WORLD)) {
			return new float[]{0.88f, 0.72f, 0.28f};
		}
		if (key.equals(GCDimensions.TITAN_WORLD)) {
			return new float[]{0.88f, 0.52f, 0.20f};
		}
		if (key.equals(GCDimensions.MARS_WORLD)) {
			return new float[]{0.55f, 0.28f, 0.18f};
		}
		if (key.equals(GCDimensions.MERCURY_WORLD)) {
			return new float[]{0.08f, 0.08f, 0.10f};
		}
		if (key.equals(GCDimensions.PROXIMA_B_WORLD)) {
			return new float[]{0.20f, 0.04f, 0.05f};
		}
		if (key.equals(GCDimensions.PROXIMA_D_WORLD)) {
			return new float[]{0.34f, 0.10f, 0.02f};
		}
		if (key.equals(GCDimensions.PROXIMA_C_WORLD)) {
			return new float[]{0.01f, 0.015f, 0.04f};
		}
		return new float[]{0.02f, 0.02f, 0.05f};
	}

	/** Binary / triple sky style for the departure world (companions during ascent). */
	private static ProximaSkyStyle styleForWorldKey(RegistryKey<World> key) {
		if (key == null) return null;
		if (key.equals(GCDimensions.ALPHA_CENTAURI_A_B_WORLD)
				|| key.equals(GCDimensions.ALPHA_CENTAURI_A_C_WORLD)
				|| key.equals(GCDimensions.ALPHA_CENTAURI_A_D_WORLD)) {
			return ProximaSkyStyle.ALPHA_CEN_A;
		}
		if (key.equals(GCDimensions.ALPHA_CENTAURI_B_B_WORLD)
				|| key.equals(GCDimensions.ALPHA_CENTAURI_B_C_WORLD)) {
			return ProximaSkyStyle.ALPHA_CEN_B;
		}
		if (key.equals(GCDimensions.PROXIMA_B_WORLD)) return ProximaSkyStyle.B;
		if (key.equals(GCDimensions.PROXIMA_D_WORLD)) return ProximaSkyStyle.D;
		if (key.equals(GCDimensions.PROXIMA_C_WORLD)) return ProximaSkyStyle.C;
		return null;
	}

	/**
	 * Host-star look for ascent: {r,g,b,sizePx}. Uses the local star of that system —
	 * not a generic Sol-white disk — so M-dwarf worlds stay red, α Cen B stays orange, etc.
	 */
	private static float[] hostStarForWorldKey(RegistryKey<World> key) {
		if (key == null) return new float[]{1.0f, 0.95f, 0.78f, 30.0f};
		ProximaSkyStyle style = styleForWorldKey(key);
		if (style != null) {
			float size = 30.0f;
			if (key.equals(GCDimensions.PROXIMA_D_WORLD)) size = 42.0f;
			else if (key.equals(GCDimensions.PROXIMA_C_WORLD)) size = 14.0f;
			else if (key.equals(GCDimensions.PROXIMA_B_WORLD)) size = 34.0f;
			else if (key.equals(GCDimensions.ALPHA_CENTAURI_A_C_WORLD)
					|| key.equals(GCDimensions.ALPHA_CENTAURI_B_C_WORLD)) size = 34.0f;
			else if (key.equals(GCDimensions.ALPHA_CENTAURI_A_D_WORLD)) size = 26.0f;
			return new float[]{style.sun()[0], style.sun()[1], style.sun()[2], size};
		}
		if (key.equals(World.OVERWORLD)) {
			return new float[]{1.0f, 0.98f, 0.85f, 30.0f};
		}
		// Venus: yellow-orange through clouds
		if (key.equals(GCDimensions.VENUS_WORLD)) {
			return new float[]{1.0f, 0.72f, 0.28f, 34.0f};
		}
		// Mars: white-yellow daytime disk
		if (key.equals(GCDimensions.MARS_WORLD)) {
			return new float[]{1.0f, 0.98f, 0.88f, 26.0f};
		}
		// Sol-system vacuum: white Sol (Mercury, Moon, Ceres, gas-giant moons, …)
		if (key.equals(GCDimensions.MOON_WORLD) || key.equals(GCDimensions.MERCURY_WORLD)
				|| key.equals(GCDimensions.PHOBOS_WORLD) || key.equals(GCDimensions.DEIMOS_WORLD)
				|| key.equals(GCDimensions.IO_WORLD) || key.equals(GCDimensions.EUROPA_WORLD)
				|| key.equals(GCDimensions.GANYMEDE_WORLD) || key.equals(GCDimensions.CALLISTO_WORLD)
				|| key.equals(GCDimensions.TITAN_WORLD) || key.equals(GCDimensions.ENCELADUS_WORLD)
				|| key.equals(GCDimensions.RHEA_WORLD) || key.equals(GCDimensions.IAPETUS_WORLD)
				|| key.equals(GCDimensions.SATURN_RINGS_WORLD)
				|| key.equals(GCDimensions.MIRANDA_WORLD) || key.equals(GCDimensions.ARIEL_WORLD)
				|| key.equals(GCDimensions.UMBRIEL_WORLD) || key.equals(GCDimensions.TITANIA_WORLD)
				|| key.equals(GCDimensions.OBERON_WORLD)
				|| key.equals(GCDimensions.TRITON_WORLD) || key.equals(GCDimensions.NEREID_WORLD)
				|| key.equals(GCDimensions.PLUTO_WORLD) || key.equals(GCDimensions.CERES_WORLD)
				|| key.equals(GCDimensions.ASTEROID_BELT_WORLD) || key.equals(GCDimensions.DEEDEE_WORLD)) {
			float size = 30.0f;
			if (key.equals(GCDimensions.MERCURY_WORLD)) size = 48.0f;
			else if (key.equals(GCDimensions.PLUTO_WORLD) || key.equals(GCDimensions.DEEDEE_WORLD)) size = 12.0f;
			else if (key.equals(GCDimensions.CERES_WORLD) || key.equals(GCDimensions.ASTEROID_BELT_WORLD)) size = 22.0f;
			return new float[]{1.0f, 1.0f, 1.0f, size};
		}
		// Real exoplanets: Kepler-22 = G; others here are M-dwarfs
		if (key.equals(GCDimensions.KEPLER_22B_WORLD)) {
			return new float[]{1.0f, 0.96f, 0.82f, 30.0f};
		}
		if (key.equals(GCDimensions.KEPLER_138B_WORLD) || key.equals(GCDimensions.KEPLER_138C_WORLD)
				|| key.equals(GCDimensions.KEPLER_138D_WORLD)
				|| key.equals(GCDimensions.K2_18B_WORLD) || key.equals(GCDimensions.K2_18C_WORLD)
				|| key.equals(GCDimensions.GJ_1214B_WORLD) || key.equals(GCDimensions.TOI_1452B_WORLD)
				|| key.equals(GCDimensions.K2V_B_WORLD) || key.equals(GCDimensions.K2V_C_WORLD)
				|| key.equals(GCDimensions.K2V_D_E_WORLD)) {
			return new float[]{1.0f, 0.35f, 0.18f, 22.0f};
		}
		return new float[]{1.0f, 0.95f, 0.78f, 30.0f};
	}

	/** White Sol bodies use {@link PlanetSkyConfig#WHITE_SUN}; tinted stars keep vanilla sun.png. */
	private static Identifier hostStarTextureForWorldKey(RegistryKey<World> key) {
		if (key == null) return PlanetSkyConfig.VANILLA_SUN;
		if (styleForWorldKey(key) != null) return PlanetSkyConfig.VANILLA_SUN;
		if (key.equals(GCDimensions.VENUS_WORLD) || key.equals(GCDimensions.MARS_WORLD)
				|| key.equals(World.OVERWORLD)) {
			return PlanetSkyConfig.VANILLA_SUN;
		}
		if (key.equals(GCDimensions.MOON_WORLD) || key.equals(GCDimensions.MERCURY_WORLD)
				|| key.equals(GCDimensions.PHOBOS_WORLD) || key.equals(GCDimensions.DEIMOS_WORLD)
				|| key.equals(GCDimensions.IO_WORLD) || key.equals(GCDimensions.EUROPA_WORLD)
				|| key.equals(GCDimensions.GANYMEDE_WORLD) || key.equals(GCDimensions.CALLISTO_WORLD)
				|| key.equals(GCDimensions.TITAN_WORLD) || key.equals(GCDimensions.ENCELADUS_WORLD)
				|| key.equals(GCDimensions.RHEA_WORLD) || key.equals(GCDimensions.IAPETUS_WORLD)
				|| key.equals(GCDimensions.SATURN_RINGS_WORLD)
				|| key.equals(GCDimensions.MIRANDA_WORLD) || key.equals(GCDimensions.ARIEL_WORLD)
				|| key.equals(GCDimensions.UMBRIEL_WORLD) || key.equals(GCDimensions.TITANIA_WORLD)
				|| key.equals(GCDimensions.OBERON_WORLD)
				|| key.equals(GCDimensions.TRITON_WORLD) || key.equals(GCDimensions.NEREID_WORLD)
				|| key.equals(GCDimensions.PLUTO_WORLD) || key.equals(GCDimensions.CERES_WORLD)
				|| key.equals(GCDimensions.ASTEROID_BELT_WORLD) || key.equals(GCDimensions.DEEDEE_WORLD)) {
			return PlanetSkyConfig.WHITE_SUN;
		}
		return PlanetSkyConfig.VANILLA_SUN;
	}

	/**
	 * No-shader path: draw ascent sky and cancel vanilla.
	 */
	public static boolean tryRender(MatrixStack matrices, Matrix4f projection, float tickDelta) {
		if (IrisCompat.isShaderPackInUse()) return false;
		if (!isAscending()) return false;
		ensureHomeSky();
		float space = spaceFactor(tickDelta);
		if (homeIsEarthAtmosphere && space < 0.02f) return false;
		if (MinecraftClient.getInstance().world == null) return false;

		renderAscentSky3D(matrices, tickDelta, space);
		return true;
	}

	/**
	 * Iris path: same 3D sky after world render (camera-relative). Not HUD pixels.
	 */
	public static void renderIrisAscentSky3D(Camera camera, Matrix4f projection, float tickDelta) {
		if (!IrisCompat.isShaderPackInUse()) return;
		if (!isAscending()) return;
		ensureHomeSky();
		float space = spaceFactor(tickDelta);
		if (homeIsEarthAtmosphere && space < 0.02f) return;
		if (MinecraftClient.getInstance().world == null) return;

		MatrixStack matrices = new MatrixStack();
		// View-space sky (same convention as vanilla renderSky)
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0f));

		RenderSystem.backupProjectionMatrix();
		RenderSystem.setProjectionMatrix(projection, com.mojang.blaze3d.systems.VertexSorter.BY_DISTANCE);
		RenderSystem.disableDepthTest();
		renderAscentSky3D(matrices, tickDelta, space);
		RenderSystem.enableDepthTest();
		RenderSystem.restoreProjectionMatrix();
	}

	/**
	 * Shared 3D ascent sky: sky box, stars, sun, planet underfoot.
	 */
	public static void renderAscentSky3D(MatrixStack matrices, float tickDelta, float space) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		if (world == null) return;

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		Matrix4f skyMat = matrices.peek().getPositionMatrix();
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		drawSkyBox(buffer, skyMat, 100.0f, space);
		BufferRenderer.drawWithGlobalProgram(buffer.end());

		float starA = MathHelper.clamp((space - 0.12f) / 0.5f, 0.0f, 1.0f);
		if (starA > 0.01f) {
			matrices.push();
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f));
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(world.getSkyAngle(tickDelta) * 360.0f));
			RenderSystem.setShader(GameRenderer::getPositionColorProgram);
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, starA);
			Matrix4f starMat = matrices.peek().getPositionMatrix();
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			drawStars(buffer, starMat, 400);
			BufferRenderer.drawWithGlobalProgram(buffer.end());
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
			matrices.pop();
		}

		// Off-world: keep the local host star solid (no fade/shrink). Earth still dims into space.
		boolean solidHostStar = !homeIsEarthAtmosphere;
		float sunA = solidHostStar ? 1.0f : (1.0f - space * 0.85f);
		float skyAngle = world.getSkyAngle(tickDelta);
		if (sunA > 0.05f) {
			matrices.push();
			ru.galacticube.client.render.sky.GalacticSkyRenderer.applySunArc(matrices, skyAngle);
			Matrix4f sunMat = matrices.peek().getPositionMatrix();
			float sunSize = solidHostStar ? homeStarSize : (30.0f * (1.0f - space * 0.6f));
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShader(GameRenderer::getPositionTexProgram);
			RenderSystem.setShaderTexture(0, homeStarTex);
			RenderSystem.setShaderColor(homeStarR, homeStarG, homeStarB, sunA);
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
			buffer.vertex(sunMat, -sunSize, 100.0f, -sunSize).texture(0.0f, 0.0f).next();
			buffer.vertex(sunMat, sunSize, 100.0f, -sunSize).texture(1.0f, 0.0f).next();
			buffer.vertex(sunMat, sunSize, 100.0f, sunSize).texture(1.0f, 1.0f).next();
			buffer.vertex(sunMat, -sunSize, 100.0f, sunSize).texture(0.0f, 1.0f).next();
			BufferRenderer.drawWithGlobalProgram(buffer.end());
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
			matrices.pop();
		}

		// Companions: same day-cycle offsets as ground sky; full opacity, no shrink
		if (homeStyle != null) {
			RenderSystem.defaultBlendFunc();
			for (ProximaSkyStyle.ExtraStar es : homeStyle.extraStars()) {
				matrices.push();
				RenderSystem.setShaderColor(es.r(), es.g(), es.b(), 1.0f);
				ru.galacticube.client.render.sky.GalacticSkyRenderer.applySunArc(matrices, skyAngle);
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(es.azimuthDeg()));
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
						es.elevationDeg() - ru.galacticube.client.render.sky.GalacticSkyRenderer.CELESTIAL_ELEVATION_DEG));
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

		// Parent body (Earth / Jupiter / Saturn / …) — same placement as GalacticSkyRenderer,
		// drawn for the whole ascent so cancelling the ground sky does not erase the parent.
		if (homeParentTex != null) {
			RenderSystem.defaultBlendFunc();
			matrices.push();
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
			ru.galacticube.client.render.sky.GalacticSkyRenderer.applySunArc(matrices, skyAngle);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(55.0f));
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-8.0f));
			Matrix4f parentMat = matrices.peek().getPositionMatrix();
			float psz = homeParentSize;
			RenderSystem.setShader(GameRenderer::getPositionTexProgram);
			RenderSystem.setShaderTexture(0, homeParentTex);
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
			buffer.vertex(parentMat, -psz, 100.0f, -psz).texture(0.0f, 0.0f).next();
			buffer.vertex(parentMat, psz, 100.0f, -psz).texture(1.0f, 0.0f).next();
			buffer.vertex(parentMat, psz, 100.0f, psz).texture(1.0f, 1.0f).next();
			buffer.vertex(parentMat, -psz, 100.0f, psz).texture(0.0f, 1.0f).next();
			BufferRenderer.drawWithGlobalProgram(buffer.end());
			matrices.pop();
		}

		// Planet underfoot — appear earlier so Iris ascent still shows the disc
		float planetA = MathHelper.clamp((space - 0.10f) / 0.55f, 0.0f, 1.0f);
		if (planetA > 0.02f) {
			float size = 8.0f + planetA * 55.0f;
			matrices.push();
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0f));
			Matrix4f planetMat = matrices.peek().getPositionMatrix();
			RenderSystem.setShader(GameRenderer::getPositionTexProgram);
			RenderSystem.setShaderTexture(0, homePlanetTex);
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, planetA);
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
			buffer.vertex(planetMat, -size, 100.0f, -size).texture(0.0f, 0.0f).next();
			buffer.vertex(planetMat, size, 100.0f, -size).texture(1.0f, 0.0f).next();
			buffer.vertex(planetMat, size, 100.0f, size).texture(1.0f, 1.0f).next();
			buffer.vertex(planetMat, -size, 100.0f, size).texture(0.0f, 1.0f).next();
			BufferRenderer.drawWithGlobalProgram(buffer.end());
			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
			matrices.pop();
		}

		RenderSystem.disableBlend();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
	}

	/**
	 * Iris HUD: darken only (covers residual shader Earth-blue). No 2D stars / GUI planet.
	 */
	public static void renderShaderBypassOverlay(DrawContext context, float tickDelta) {
		if (!IrisCompat.isShaderPackInUse()) return;
		if (!isAscending()) return;
		ensureHomeSky();
		float space = spaceFactor(tickDelta);
		if (homeIsEarthAtmosphere && space < 0.02f) return;

		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null) return;

		int w = client.getWindow().getScaledWidth();
		int h = client.getWindow().getScaledHeight();

		float r = MathHelper.lerp(space, homeR, 0.0f);
		float g = MathHelper.lerp(space, homeG, 0.0f);
		float b = MathHelper.lerp(space, homeB, 0.0f);
		// Soft darken so Iris sky leak is muted; 3D pass already drew stars/planet
		float cover = homeIsEarthAtmosphere
				? MathHelper.clamp(space * 0.55f, 0.0f, 0.55f)
				: MathHelper.clamp(0.35f + space * 0.25f, 0.35f, 0.60f);
		int a = MathHelper.clamp((int) (cover * 255.0f), 0, 255);
		int ar = MathHelper.clamp((int) (r * 255), 0, 255);
		int ag = MathHelper.clamp((int) (g * 255), 0, 255);
		int ab = MathHelper.clamp((int) (b * 255), 0, 255);
		context.fill(0, 0, w, h, (a << 24) | (ar << 16) | (ag << 8) | ab);
	}

	public static float[] ascentSkyRgb(float tickDelta) {
		ensureHomeSky();
		float space = spaceFactor(tickDelta);
		return new float[] {
				MathHelper.lerp(space, homeR, 0.0f),
				MathHelper.lerp(space, homeG, 0.0f),
				MathHelper.lerp(space, homeB, 0.0f)
		};
	}

	/**
	 * Parent planet GUI texture for moon departures (same assets as ground sky billboards).
	 * Null = no parent disc (planets / belts / exo).
	 */
	private static Identifier parentTextureForWorldKey(RegistryKey<World> key) {
		if (key == null) return null;
		if (key.equals(GCDimensions.MOON_WORLD)) return EARTH;
		if (key.equals(GCDimensions.PHOBOS_WORLD) || key.equals(GCDimensions.DEIMOS_WORLD)) {
			return GalacticubeMod.id("textures/gui/planet_mars.png");
		}
		if (key.equals(GCDimensions.IO_WORLD) || key.equals(GCDimensions.EUROPA_WORLD)
				|| key.equals(GCDimensions.GANYMEDE_WORLD) || key.equals(GCDimensions.CALLISTO_WORLD)) {
			return GalacticubeMod.id("textures/gui/planet_jupiter.png");
		}
		if (key.equals(GCDimensions.TITAN_WORLD) || key.equals(GCDimensions.ENCELADUS_WORLD)
				|| key.equals(GCDimensions.RHEA_WORLD) || key.equals(GCDimensions.IAPETUS_WORLD)
				|| key.equals(GCDimensions.SATURN_RINGS_WORLD)) {
			return GalacticubeMod.id("textures/gui/planet_saturn.png");
		}
		if (key.equals(GCDimensions.MIRANDA_WORLD) || key.equals(GCDimensions.ARIEL_WORLD)
				|| key.equals(GCDimensions.UMBRIEL_WORLD) || key.equals(GCDimensions.TITANIA_WORLD)
				|| key.equals(GCDimensions.OBERON_WORLD)) {
			return GalacticubeMod.id("textures/gui/planet_uranus.png");
		}
		if (key.equals(GCDimensions.TRITON_WORLD) || key.equals(GCDimensions.NEREID_WORLD)) {
			return GalacticubeMod.id("textures/gui/planet_neptune.png");
		}
		return null;
	}

	/** Match {@link ru.galacticube.client.render.sky.PlanetSkyConfigs} parent angular sizes. */
	private static float parentSizeForWorldKey(RegistryKey<World> key) {
		if (key == null) return 40.0f;
		float radiusFrac = 0.10f;
		if (key.equals(GCDimensions.MOON_WORLD)) radiusFrac = 0.125f;
		else if (key.equals(GCDimensions.PHOBOS_WORLD)) radiusFrac = 0.16f;
		else if (key.equals(GCDimensions.DEIMOS_WORLD)) radiusFrac = 0.09f;
		else if (key.equals(GCDimensions.IO_WORLD)) radiusFrac = 0.12f;
		else if (key.equals(GCDimensions.EUROPA_WORLD)) radiusFrac = 0.10f;
		else if (key.equals(GCDimensions.GANYMEDE_WORLD)) radiusFrac = 0.08f;
		else if (key.equals(GCDimensions.CALLISTO_WORLD)) radiusFrac = 0.06f;
		else if (key.equals(GCDimensions.SATURN_RINGS_WORLD)) radiusFrac = 0.22f;
		else if (key.equals(GCDimensions.TITAN_WORLD)) radiusFrac = 0.06f;
		else if (key.equals(GCDimensions.ENCELADUS_WORLD)) radiusFrac = 0.11f;
		else if (key.equals(GCDimensions.RHEA_WORLD)) radiusFrac = 0.08f;
		else if (key.equals(GCDimensions.IAPETUS_WORLD)) radiusFrac = 0.05f;
		else if (key.equals(GCDimensions.MIRANDA_WORLD)) radiusFrac = 0.10f;
		else if (key.equals(GCDimensions.ARIEL_WORLD)) radiusFrac = 0.08f;
		else if (key.equals(GCDimensions.UMBRIEL_WORLD)) radiusFrac = 0.085f;
		else if (key.equals(GCDimensions.TITANIA_WORLD)) radiusFrac = 0.07f;
		else if (key.equals(GCDimensions.OBERON_WORLD)) radiusFrac = 0.06f;
		else if (key.equals(GCDimensions.TRITON_WORLD)) radiusFrac = 0.09f;
		else if (key.equals(GCDimensions.NEREID_WORLD)) radiusFrac = 0.05f;
		return Math.max(22.0f, Math.min(55.0f, radiusFrac * 320.0f));
	}

	private static Identifier planetTextureForWorldKey(RegistryKey<World> key) {
		if (key == null) return FALLBACK_BODY;
		if (key.equals(World.OVERWORLD)) return EARTH;

		String path = key.getValue().getPath();
		return switch (path) {
			case "phobos" -> GalacticubeMod.id("textures/gui/phobos.png");
			case "deimos" -> GalacticubeMod.id("textures/gui/deimos.png");
			case "io", "europa", "ganymede", "callisto",
					"titan", "enceladus", "rhea", "iapetus",
					"miranda", "ariel", "umbriel", "titania", "oberon",
					"triton", "nereid" -> GalacticubeMod.id("textures/gui/moon_" + path + ".png");
			case "moon", "mars", "venus", "mercury", "pluto", "ceres", "asteroid_belt",
					"alpha_centauri_a_b", "alpha_centauri_a_c", "alpha_centauri_a_d",
					"alpha_centauri_b_b", "alpha_centauri_b_c",
					"kepler_22b", "kepler_138b", "kepler_138c", "kepler_138d",
					"k2_18b", "k2_18c", "gj_1214b", "toi_1452b",
					"k2v_b", "k2v_c", "k2v_d_e", "deedee" ->
					GalacticubeMod.id("textures/gui/planet_" + path + ".png");
			default -> {
				if ("galacticube".equals(key.getValue().getNamespace())) {
					yield GalacticubeMod.id("textures/gui/planet_" + path + ".png");
				}
				yield FALLBACK_BODY;
			}
		};
	}

	private static void drawSkyBox(BufferBuilder buffer, Matrix4f mat, float radius, float blackness) {
		float br = MathHelper.lerp(blackness, homeR, 0.0f);
		float bg = MathHelper.lerp(blackness, homeG, 0.0f);
		float bb = MathHelper.lerp(blackness, homeB, 0.0f);
		int a = 255;
		int R = MathHelper.clamp((int) (br * 255), 0, 255);
		int G = MathHelper.clamp((int) (bg * 255), 0, 255);
		int B = MathHelper.clamp((int) (bb * 255), 0, 255);
		float r = radius;
		buffer.vertex(mat, -r, r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, -r, r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, -r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, r, -r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, r, -r, r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, r, r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, -r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, -r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, r, -r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, -r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, -r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, -r, r).color(R, G, B, a).next();
		buffer.vertex(mat, -r, r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, -r, r).color(R, G, B, a).next();
		buffer.vertex(mat, r, -r, -r).color(R, G, B, a).next();
		buffer.vertex(mat, r, r, -r).color(R, G, B, a).next();
	}

	private static void drawStars(BufferBuilder buffer, Matrix4f mat, int count) {
		Random random = Random.create(10842L);
		for (int i = 0; i < count; i++) {
			double x = random.nextDouble() * 2.0 - 1.0;
			double y = random.nextDouble() * 2.0 - 1.0;
			double z = random.nextDouble() * 2.0 - 1.0;
			double dist = x * x + y * y + z * z;
			if (dist < 0.01 || dist > 1.0) continue;
			dist = 1.0 / Math.sqrt(dist);
			x *= dist;
			y *= dist;
			z *= dist;
			double px = x * 100.0;
			double py = y * 100.0;
			double pz = z * 100.0;
			double angle = Math.atan2(x, z);
			double pitch = Math.atan2(Math.sqrt(x * x + z * z), y);
			double ca = Math.cos(angle), sa = Math.sin(angle);
			double cp = Math.cos(pitch), sp = Math.sin(pitch);
			float size = 0.15f + random.nextFloat() * 0.25f;
			int bright = 180 + random.nextInt(75);
			for (int j = 0; j < 4; j++) {
				double u = (j & 2) - 1;
				double v = ((j + 1) & 2) - 1;
				double up = u * size;
				double vp = v * size;
				double dx = up * ca - vp * sa * sp;
				double dy = vp * cp;
				double dz = up * sa + vp * ca * sp;
				buffer.vertex(mat, (float) (px + dx), (float) (py + dy), (float) (pz + dz))
						.color(bright, bright, bright, 255).next();
			}
		}
	}
}
