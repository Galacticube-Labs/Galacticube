package ru.galacticube.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;
import ru.galacticube.client.render.sky.GalacticSkyRenderer;
import ru.galacticube.client.render.sky.GcSkyMath;
import ru.galacticube.client.render.sky.PlanetSkyConfig;
import ru.galacticube.client.render.sky.PlanetSkyConfigs;
import ru.galacticube.content.GCDimensions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Client sky registration for Galacticube dimensions.
 * All worlds use {@link GalacticSkyRenderer} (vanilla-style vacuum sky like the Moon).
 */
public final class GCMoonRendering {
	private GCMoonRendering() {}

	private static final Identifier TEX_JUPITER = ru.galacticube.GalacticubeMod.id("textures/gui/planet_jupiter.png");
	private static final Identifier TEX_SATURN = ru.galacticube.GalacticubeMod.id("textures/gui/planet_saturn.png");
	private static final Identifier TEX_URANUS = ru.galacticube.GalacticubeMod.id("textures/gui/planet_uranus.png");
	private static final Identifier TEX_NEPTUNE = ru.galacticube.GalacticubeMod.id("textures/gui/planet_neptune.png");
	private static final Identifier TEX_PHOBOS = ru.galacticube.GalacticubeMod.id("textures/gui/phobos.png");
	private static final Identifier TEX_DEIMOS = ru.galacticube.GalacticubeMod.id("textures/gui/deimos.png");
	private static final float BASE_SUN_SIZE = 20.0f;

	// Sky palette presets (top/bottom) for different atmospheres
	private static final int SKY_BLACK_TOP = 0xFF000000;
	private static final int SKY_BLACK_BOTTOM = 0xFF000010;
	private static final int SKY_MARS_TOP = 0xFF8A5A2B;     // dusty orange-brown
	private static final int SKY_MARS_BOTTOM = 0xFF2A1410;  // dark red-brown
	// Mercury: day is bright-ish (user request), night is very dark (handled dynamically in registerStarSky).
	private static final int SKY_MERCURY_TOP = 0xFF5A5A5A;
	private static final int SKY_MERCURY_BOTTOM = 0xFF1E1E1E;
	private static final int SKY_ICE_TOP = 0xFF0A1020;      // cold dark blue
	private static final int SKY_ICE_BOTTOM = 0xFF000010;
	// Alpha Centauri A (G2V - yellow-white like Sun)
	private static final int SKY_ALPHA_CEN_A_B_TOP = 0xFFADE026;    // blue-white (habitable zone, Earth-like)
	private static final int SKY_ALPHA_CEN_A_B_BOTTOM = 0xFFCCCCCC; // white fog
	private static final int SKY_ALPHA_CEN_A_C_TOP = 0xFFFF8000;    // orange (hot inner planet)
	private static final int SKY_ALPHA_CEN_A_C_BOTTOM = 0xFFFF8000;
	private static final int SKY_ALPHA_CEN_A_D_TOP = 0xFF505050;    // dark blue-gray (cold outer planet)
	private static final int SKY_ALPHA_CEN_A_D_BOTTOM = 0xFF505050;
	// Alpha Centauri B (K1V - orange star)
	private static final int SKY_ALPHA_CEN_B_B_TOP = 0xFFFF8000;     // orange (habitable zone, K-star)
	private static final int SKY_ALPHA_CEN_B_B_BOTTOM = 0xFFFF8000;
	private static final int SKY_ALPHA_CEN_B_C_TOP = 0xFFFF6600;    // red-orange (very hot inner planet)
	private static final int SKY_ALPHA_CEN_B_C_BOTTOM = 0xFFFF6600;
	// Ocean worlds (exoplanets)
	private static final int SKY_OCEAN_TOP = 0xFF4A90E2;        // bright blue (ocean world sky)
	private static final int SKY_OCEAN_BOTTOM = 0xFF6BB3FF;     // lighter blue near horizon
	private static final int SKY_HYCEAN_TOP = 0xFF3A7AB8;      // deeper blue (Hycean - dense atmosphere)
	private static final int SKY_HYCEAN_BOTTOM = 0xFF5A9AE8;
	private static final int SKY_MINI_NEPTUNE_TOP = 0xFF2A5A88; // dark blue-gray (mini-Neptune - thick clouds)
	private static final int SKY_MINI_NEPTUNE_BOTTOM = 0xFF4A7AA8;
	// Large radius reduces perspective "walls" feeling (closer sky looks like a box).
	// Vanilla skies are rendered at a large distance too.
	private static final float SKY_RADIUS = 512.0f;
	private static final float SKY_SCALE = SKY_RADIUS / 100.0f; // keep visual sizes similar to when radius was 100
	// Larger factor makes stars more visible as distinct square pixels (galactic-map style).
	private static final float STAR_SIZE_FACTOR = 0.50f;

	/**
	 * Sky meshes use a sphere around the local origin ({@link #SKY_RADIUS}). Move it to the camera
	 * so the dome surrounds the player everywhere in the world (negative translation kept the dome at 0,0,0).
	 */
	private static void translateSkyToCamera(MatrixStack stack, Camera camera) {
		Vec3d p = camera.getPos();
		stack.translate(p.x, p.y, p.z);
	}

	public static void register() {
		// SkyType.END + NaN cloud height: Iris won't pick overworld volumetric clouds.
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("vacuum"),
				new VacuumDimensionEffects());
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("venus"),
				new VenusDimensionEffects());
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("mars"),
				new MarsDimensionEffects());
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("titan"),
				new TitanDimensionEffects());

		// Thin-atmosphere / habitable worlds: day-cycle fog matching the sky palette.
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("atmosphere_pluto"),
				new AtmosphereDimensionEffects(ru.galacticube.client.render.sky.DayCycleSkyColors.PLUTO));
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("atmosphere_triton"),
				new AtmosphereDimensionEffects(ru.galacticube.client.render.sky.DayCycleSkyColors.TRITON));
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("atmosphere_ocean"),
				new AtmosphereDimensionEffects(ru.galacticube.client.render.sky.DayCycleSkyColors.OCEAN_EXO));
		DimensionRenderingRegistry.registerDimensionEffects(
				ru.galacticube.GalacticubeMod.id("atmosphere_red_dwarf"),
				new AtmosphereDimensionEffects(ru.galacticube.client.render.sky.DayCycleSkyColors.RED_DWARF_EXO));

		// Disable clouds/weather completely
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.MOON_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.MOON_WORLD, (WorldRenderContext context) -> {});

		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MOON_WORLD, new GalacticSkyRenderer(PlanetSkyConfigs.MOON));
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(GCDimensions.MOON_WORLD, PlanetSkyConfigs.MOON);
		
		// Mars rendering - standard sky with two moons (Phobos and Deimos)
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.MARS_WORLD, (WorldRenderContext context) -> {});
		// Custom weather renderer for Mars - dust storms with custom texture
		DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.MARS_WORLD, (WorldRenderContext context) -> {
			ru.galacticube.client.render.weather.MarsDustStormRenderer.render(context);
		});
		
		// Using standard Minecraft sky (no custom renderer)
		// To enable custom sky with two moons, uncomment this:
		/*
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MARS_WORLD, (WorldRenderContext context) -> {
			// Get world time to calculate sun/moon positions
			net.minecraft.client.world.ClientWorld world = context.world();
			float timeOfDay = world.getTimeOfDay();
			
			// Setup rendering
			RenderSystem.depthMask(false);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShader(GameRenderer::getPositionColorProgram);
			
			context.matrixStack().push();
			
			net.minecraft.client.render.Camera camera = context.camera();
			float yaw = camera.getYaw();
			float pitch = camera.getPitch();
			
			org.joml.Quaternionf yawQuat = new org.joml.Quaternionf().rotateY((float)Math.toRadians(-yaw));
			org.joml.Quaternionf pitchQuat = new org.joml.Quaternionf().rotateX((float)Math.toRadians(pitch));
			context.matrixStack().multiply(yawQuat);
			context.matrixStack().multiply(pitchQuat);
			
			Matrix4f mat = context.matrixStack().peek().getPositionMatrix();
			
			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder buffer = tessellator.getBuffer();
			MinecraftClient client = MinecraftClient.getInstance();
			
			// 1. Draw yellow sky gradient (Mars has yellow sky due to dust)
			RenderSystem.disableDepthTest();
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			for (int i = 0; i < 8; i++) {
				double angle = i * Math.PI / 4.0;
				float x1 = (float)(Math.cos(angle) * 100.0);
				float z1 = (float)(Math.sin(angle) * 100.0);
				float x2 = (float)(Math.cos(angle + Math.PI / 4.0) * 100.0);
				float z2 = (float)(Math.sin(angle + Math.PI / 4.0) * 100.0);
				// Yellow gradient - darker yellow at top, lighter at bottom
				buffer.vertex(mat, x1, 100.0f, z1).color(200, 180, 100, 255).next();
				buffer.vertex(mat, x2, 100.0f, z2).color(200, 180, 100, 255).next();
				buffer.vertex(mat, x2, -100.0f, z2).color(255, 240, 180, 255).next();
				buffer.vertex(mat, x1, -100.0f, z1).color(255, 240, 180, 255).next();
			}
			tessellator.draw();
			
			// 2. Draw stars
			java.util.Random starRandom = new java.util.Random(12345L);
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			for (int i = 0; i < 1500; i++) {
				starRandom.setSeed(i * 1000L);
				double theta = starRandom.nextDouble() * 2.0 * Math.PI;
				double phi = Math.acos(2.0 * starRandom.nextDouble() - 1.0);
				double radius = 100.0;
				float x = (float)(radius * Math.sin(phi) * Math.cos(theta));
				float y = (float)(radius * Math.sin(phi) * Math.sin(theta));
				float z = (float)(radius * Math.cos(phi));
				int brightness = starRandom.nextInt(150) + 100;
				float size = (starRandom.nextInt(2) + 1) * 0.2f;
				buffer.vertex(mat, x - size, y - size, z).color(brightness, brightness, brightness, 255).next();
				buffer.vertex(mat, x + size, y - size, z).color(brightness, brightness, brightness, 255).next();
				buffer.vertex(mat, x + size, y + size, z).color(brightness, brightness, brightness, 255).next();
				buffer.vertex(mat, x - size, y + size, z).color(brightness, brightness, brightness, 255).next();
			}
			tessellator.draw();
			
			// 3. Draw sun (standard Minecraft sun position)
			float sunAngle = (float)(timeOfDay * 2.0 * Math.PI - Math.PI / 2.0);
			float sunDistance = 100.0f;
			float sunX = (float)(Math.cos(sunAngle) * sunDistance);
			float sunY = (float)(Math.sin(sunAngle) * sunDistance);
			float sunZ = 0.0f;
			float sunSize = 20.0f;
			
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			// Sun core
			float coreSize = sunSize * 0.6f;
			buffer.vertex(mat, sunX - coreSize, sunY - coreSize, sunZ).color(255, 255, 200, 255).next();
			buffer.vertex(mat, sunX + coreSize, sunY - coreSize, sunZ).color(255, 255, 200, 255).next();
			buffer.vertex(mat, sunX + coreSize, sunY + coreSize, sunZ).color(255, 255, 200, 255).next();
			buffer.vertex(mat, sunX - coreSize, sunY + coreSize, sunZ).color(255, 255, 200, 255).next();
			// Sun glow
			for (int i = 0; i < 8; i++) {
				double angle = i * Math.PI / 4.0;
				float x1 = sunX + (float)(Math.cos(angle) * sunSize * 0.8f);
				float y1 = sunY + (float)(Math.sin(angle) * sunSize * 0.8f);
				float x2 = sunX + (float)(Math.cos(angle + Math.PI / 4.0) * sunSize * 0.8f);
				float y2 = sunY + (float)(Math.sin(angle + Math.PI / 4.0) * sunSize * 0.8f);
				buffer.vertex(mat, x1, y1, sunZ).color(255, 220, 150, 200).next();
				buffer.vertex(mat, x2, y2, sunZ).color(255, 220, 150, 200).next();
				buffer.vertex(mat, sunX, sunY, sunZ).color(255, 255, 200, 255).next();
				buffer.vertex(mat, x1, y1, sunZ).color(255, 220, 150, 200).next();
			}
			tessellator.draw();
			
			// 4. Draw two moons (Phobos and Deimos) with textures
			// Calculate moon position (like standard Minecraft moon)
			float moonDistance = 100.0f;
			float moonAngle = (float)(timeOfDay * 2.0 * Math.PI - Math.PI / 2.0);
			float moonElevation = 0.0f;
			
			// Phobos (larger moon) - replaces standard moon position
			float phobosSize = 10.0f;
			float phobosX = (float)(Math.cos(moonAngle) * Math.cos(moonElevation) * moonDistance);
			float phobosY = (float)(Math.sin(moonElevation) * moonDistance);
			float phobosZ = (float)(Math.sin(moonAngle) * Math.cos(moonElevation) * moonDistance);
			
			// Deimos (smaller moon) - positioned next to Phobos, slightly above
			float deimosSize = 7.0f;
			float deimosOffsetX = 15.0f; // Offset to the right of Phobos
			float deimosOffsetY = 12.0f; // Offset above Phobos
			float deimosX = phobosX + deimosOffsetX;
			float deimosY = phobosY + deimosOffsetY;
			float deimosZ = phobosZ;
			
			// Draw Phobos with texture
			Identifier phobosTexture = ru.galacticube.GalacticubeMod.id("textures/gui/phobos.png");
			try {
				// Try to load texture
				var resource = client.getResourceManager().getResource(phobosTexture);
				if (resource.isPresent()) {
					// Use texture shader
					RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
					RenderSystem.setShaderTexture(0, phobosTexture);
					buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
					buffer.vertex(mat, phobosX - phobosSize, phobosY - phobosSize, phobosZ).texture(0.0f, 0.0f).color(255, 255, 255, 255).next();
					buffer.vertex(mat, phobosX + phobosSize, phobosY - phobosSize, phobosZ).texture(1.0f, 0.0f).color(255, 255, 255, 255).next();
					buffer.vertex(mat, phobosX + phobosSize, phobosY + phobosSize, phobosZ).texture(1.0f, 1.0f).color(255, 255, 255, 255).next();
					buffer.vertex(mat, phobosX - phobosSize, phobosY + phobosSize, phobosZ).texture(0.0f, 1.0f).color(255, 255, 255, 255).next();
					tessellator.draw();
				} else {
					throw new Exception("Texture not found");
				}
			} catch (Exception e) {
				// Fallback: draw simple gray circle for Phobos
				RenderSystem.setShader(GameRenderer::getPositionColorProgram);
				buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
				buffer.vertex(mat, phobosX - phobosSize, phobosY - phobosSize, phobosZ).color(100, 90, 85, 255).next();
				buffer.vertex(mat, phobosX + phobosSize, phobosY - phobosSize, phobosZ).color(100, 90, 85, 255).next();
				buffer.vertex(mat, phobosX + phobosSize, phobosY + phobosSize, phobosZ).color(100, 90, 85, 255).next();
				buffer.vertex(mat, phobosX - phobosSize, phobosY + phobosSize, phobosZ).color(100, 90, 85, 255).next();
				tessellator.draw();
			}
			
			// Draw Deimos with texture
			Identifier deimosTexture = ru.galacticube.GalacticubeMod.id("textures/gui/deimos.png");
			try {
				// Try to load texture
				var resource = client.getResourceManager().getResource(deimosTexture);
				if (resource.isPresent()) {
					// Use texture shader
					RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
					RenderSystem.setShaderTexture(0, deimosTexture);
					buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
					buffer.vertex(mat, deimosX - deimosSize, deimosY - deimosSize, deimosZ).texture(0.0f, 0.0f).color(255, 255, 255, 255).next();
					buffer.vertex(mat, deimosX + deimosSize, deimosY - deimosSize, deimosZ).texture(1.0f, 0.0f).color(255, 255, 255, 255).next();
					buffer.vertex(mat, deimosX + deimosSize, deimosY + deimosSize, deimosZ).texture(1.0f, 1.0f).color(255, 255, 255, 255).next();
					buffer.vertex(mat, deimosX - deimosSize, deimosY + deimosSize, deimosZ).texture(0.0f, 1.0f).color(255, 255, 255, 255).next();
					tessellator.draw();
				} else {
					throw new Exception("Texture not found");
				}
			} catch (Exception e) {
				// Fallback: draw simple gray circle for Deimos
				RenderSystem.setShader(GameRenderer::getPositionColorProgram);
				buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
				buffer.vertex(mat, deimosX - deimosSize, deimosY - deimosSize, deimosZ).color(110, 105, 100, 255).next();
				buffer.vertex(mat, deimosX + deimosSize, deimosY - deimosSize, deimosZ).color(110, 105, 100, 255).next();
				buffer.vertex(mat, deimosX + deimosSize, deimosY + deimosSize, deimosZ).color(110, 105, 100, 255).next();
				buffer.vertex(mat, deimosX - deimosSize, deimosY + deimosSize, deimosZ).color(110, 105, 100, 255).next();
				tessellator.draw();
			}
			
			RenderSystem.enableDepthTest();
			context.matrixStack().pop();

			RenderSystem.disableBlend();
			RenderSystem.depthMask(true);
		});
		*/
		// End of temporarily disabled custom sky renderer
		
		// Venus: yellow atmosphere sky + thick clouds + acid rain
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.VENUS_WORLD, GCMoonRendering::renderVenusClouds);
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.VENUS_WORLD, new GalacticSkyRenderer(PlanetSkyConfigs.VENUS));
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(GCDimensions.VENUS_WORLD, PlanetSkyConfigs.VENUS);
		DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.VENUS_WORLD, (WorldRenderContext context) -> {
			ru.galacticube.client.render.weather.VenusAcidRainRenderer.render(context);
		});

		// ===== Vacuum sky + no clouds for all Galacticube worlds =====
		// Earth orbit — void with Earth billboard (stations)
		registerVacuumWorld(GCDimensions.EARTH_ORBIT_WORLD, PlanetSkyConfigs.MOON);
		registerVacuumWorld(GCDimensions.MERCURY_WORLD, PlanetSkyConfigs.MERCURY);
		DimensionRenderingRegistry.registerWeatherRenderer(GCDimensions.MERCURY_WORLD, (WorldRenderContext context) -> {
			ru.galacticube.client.render.weather.MercurySolarStormRenderer.render(context);
		});
		// Mars: same vacuum sky as before + Phobos/Deimos billboards on top
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.MARS_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MARS_WORLD, new ru.galacticube.client.render.sky.MarsVacuumSkyRenderer());
		// Phobos/Deimos: Mars parent + sibling moon in the sky
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.PHOBOS_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.PHOBOS_WORLD, ru.galacticube.client.render.sky.MarsMoonSkyRenderer.PHOBOS);
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(GCDimensions.PHOBOS_WORLD, PlanetSkyConfigs.PHOBOS);
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.DEIMOS_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.DEIMOS_WORLD, ru.galacticube.client.render.sky.MarsMoonSkyRenderer.DEIMOS);
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(GCDimensions.DEIMOS_WORLD, PlanetSkyConfigs.DEIMOS);
		registerVacuumWorld(GCDimensions.IO_WORLD, PlanetSkyConfigs.IO);
		registerVacuumWorld(GCDimensions.EUROPA_WORLD, PlanetSkyConfigs.EUROPA);
		registerVacuumWorld(GCDimensions.GANYMEDE_WORLD, PlanetSkyConfigs.GANYMEDE);
		registerVacuumWorld(GCDimensions.CALLISTO_WORLD, PlanetSkyConfigs.CALLISTO);
		// Titan: orange haze (not vacuum) — effects + dense clouds + orange sky
		registerVacuumWorld(GCDimensions.SATURN_RINGS_WORLD, PlanetSkyConfigs.SATURN_RINGS);
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.TITAN_WORLD, GCMoonRendering::renderTitanClouds);
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.TITAN_WORLD, new GalacticSkyRenderer(PlanetSkyConfigs.TITAN));
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(GCDimensions.TITAN_WORLD, PlanetSkyConfigs.TITAN);
		registerVacuumWorld(GCDimensions.ENCELADUS_WORLD, PlanetSkyConfigs.ENCELADUS);
		registerVacuumWorld(GCDimensions.RHEA_WORLD, PlanetSkyConfigs.RHEA);
		registerVacuumWorld(GCDimensions.IAPETUS_WORLD, PlanetSkyConfigs.IAPETUS);
		registerVacuumWorld(GCDimensions.MIRANDA_WORLD, PlanetSkyConfigs.MIRANDA);
		registerVacuumWorld(GCDimensions.ARIEL_WORLD, PlanetSkyConfigs.ARIEL);
		registerVacuumWorld(GCDimensions.UMBRIEL_WORLD, PlanetSkyConfigs.UMBRIEL);
		registerVacuumWorld(GCDimensions.TITANIA_WORLD, PlanetSkyConfigs.TITANIA);
		registerVacuumWorld(GCDimensions.OBERON_WORLD, PlanetSkyConfigs.OBERON);
		registerVacuumWorld(GCDimensions.TRITON_WORLD, PlanetSkyConfigs.TRITON);
		registerVacuumWorld(GCDimensions.NEREID_WORLD, PlanetSkyConfigs.NEREID);
		registerVacuumWorld(GCDimensions.PLUTO_WORLD, PlanetSkyConfigs.PLUTO);
		registerVacuumWorld(GCDimensions.CERES_WORLD, PlanetSkyConfigs.CERES);
		registerVacuumWorld(GCDimensions.ASTEROID_BELT_WORLD, PlanetSkyConfigs.ASTEROID_BELT);

		// α Cen A planets: G2V primary + visible orange B + distant Proxima
		registerStyledVacuumWorld(GCDimensions.ALPHA_CENTAURI_A_B_WORLD, PlanetSkyConfigs.ALPHA_CEN_A_B,
				ru.galacticube.client.render.sky.ProximaSkyStyle.ALPHA_CEN_A);
		registerStyledVacuumWorld(GCDimensions.ALPHA_CENTAURI_A_C_WORLD, PlanetSkyConfigs.ALPHA_CEN_A_C,
				ru.galacticube.client.render.sky.ProximaSkyStyle.ALPHA_CEN_A_HOT);
		registerStyledVacuumWorld(GCDimensions.ALPHA_CENTAURI_A_D_WORLD, PlanetSkyConfigs.ALPHA_CEN_A_D,
				ru.galacticube.client.render.sky.ProximaSkyStyle.ALPHA_CEN_A_COLD);
		// α Cen B planets: K1V primary + visible yellow-white A + distant Proxima
		registerStyledVacuumWorld(GCDimensions.ALPHA_CENTAURI_B_B_WORLD, PlanetSkyConfigs.ALPHA_CEN_B_B,
				ru.galacticube.client.render.sky.ProximaSkyStyle.ALPHA_CEN_B);
		registerStyledVacuumWorld(GCDimensions.ALPHA_CENTAURI_B_C_WORLD, PlanetSkyConfigs.ALPHA_CEN_B_C,
				ru.galacticube.client.render.sky.ProximaSkyStyle.ALPHA_CEN_B_HOT);

		// Proxima Centauri (2.1): crimson / furnace / dark skies with Alpha Centauri A/B as bright stars
		registerStyledVacuumWorld(GCDimensions.PROXIMA_B_WORLD, PlanetSkyConfigs.PROXIMA_B, ru.galacticube.client.render.sky.ProximaSkyStyle.B);
		registerStyledVacuumWorld(GCDimensions.PROXIMA_D_WORLD, PlanetSkyConfigs.PROXIMA_D, ru.galacticube.client.render.sky.ProximaSkyStyle.D);
		registerStyledVacuumWorld(GCDimensions.PROXIMA_C_WORLD, PlanetSkyConfigs.PROXIMA_C, ru.galacticube.client.render.sky.ProximaSkyStyle.C);

		registerVacuumWorld(GCDimensions.KEPLER_22B_WORLD, PlanetSkyConfigs.EXO_G);
		registerVacuumWorld(GCDimensions.KEPLER_138B_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.KEPLER_138C_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.KEPLER_138D_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.K2_18B_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.K2_18C_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.GJ_1214B_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.TOI_1452B_WORLD, PlanetSkyConfigs.EXO_M);

		// Barnard's Star (quiet M4V) — red dwarf disk, not Sol yellow
		registerStyledVacuumWorld(GCDimensions.BARNARD_B_WORLD, PlanetSkyConfigs.BARNARD_B,
				ru.galacticube.client.render.sky.ProximaSkyStyle.BARNARD);
		registerStyledVacuumWorld(GCDimensions.BARNARD_C_WORLD, PlanetSkyConfigs.BARNARD_C,
				ru.galacticube.client.render.sky.ProximaSkyStyle.BARNARD);
		registerStyledVacuumWorld(GCDimensions.BARNARD_D_WORLD, PlanetSkyConfigs.BARNARD_D,
				ru.galacticube.client.render.sky.ProximaSkyStyle.BARNARD);

		// Optional / leftover worlds
		registerVacuumWorld(GCDimensions.DEEDEE_WORLD, PlanetSkyConfigs.DEEDEE);
		registerVacuumWorld(GCDimensions.K2V_B_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.K2V_C_WORLD, PlanetSkyConfigs.EXO_M);
		registerVacuumWorld(GCDimensions.K2V_D_E_WORLD, PlanetSkyConfigs.EXO_M);
	}

	/** Vacuum sky with optional companion-star style (α Cen / Proxima). */
	private static void registerStyledVacuumWorld(net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
												  PlanetSkyConfig config, ru.galacticube.client.render.sky.ProximaSkyStyle style) {
		DimensionRenderingRegistry.registerCloudRenderer(worldKey, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerSkyRenderer(worldKey, new GalacticSkyRenderer(config, style));
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(worldKey, config, style);
	}

	/** Sky + empty cloud pass (Fabric); dimension_type must use effects {@code galacticube:vacuum}. */
	private static void registerVacuumWorld(net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey, PlanetSkyConfig config) {
		DimensionRenderingRegistry.registerCloudRenderer(worldKey, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerSkyRenderer(worldKey, new GalacticSkyRenderer(config));
		ru.galacticube.client.render.sky.SkyCelestialRegistry.register(worldKey, config);
	}

	/**
	 * Titan: dense orange hydrocarbon haze clouds (3 layers).
	 */
	private static void renderTitanClouds(WorldRenderContext context) {
		net.minecraft.client.world.ClientWorld world = context.world();
		net.minecraft.client.render.Camera camera = context.camera();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		var matrices = context.matrixStack();
		matrices.push();

		double camX = camera.getPos().x;
		double camY = camera.getPos().y;
		double camZ = camera.getPos().z;
		matrices.translate(-camX, -camY, -camZ);

		Matrix4f mat = matrices.peek().getPositionMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		long time = world.getTime();
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.0f, 110.0f, 0.52f, 200, 210, 120, 45);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.35f, 125.0f, 0.44f, 170, 190, 105, 40);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.70f, 140.0f, 0.36f, 140, 170, 90, 35);

		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}

	/**
	 * Venus: thick yellow-grey sulfuric clouds (3 layers).
	 */
	private static void renderVenusClouds(WorldRenderContext context) {
		net.minecraft.client.world.ClientWorld world = context.world();
		net.minecraft.client.render.Camera camera = context.camera();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		var matrices = context.matrixStack();
		matrices.push();

		double camX = camera.getPos().x;
		double camY = camera.getPos().y;
		double camZ = camera.getPos().z;
		matrices.translate(-camX, -camY, -camZ);

		Matrix4f mat = matrices.peek().getPositionMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		long time = world.getTime();
		// Yellow-ochre sulfuric cloud layers
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.0f, 118.0f, 0.48f, 180, 210, 185, 95);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.33f, 132.0f, 0.42f, 160, 200, 170, 80);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.66f, 148.0f, 0.36f, 140, 190, 155, 70);

		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}

	private static void drawCloudLayer(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat,
	                                   double camX, double camY, double camZ, long time,
	                                   float phase, float heightAboveCam, float alpha, int quads) {
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, phase, heightAboveCam, alpha, quads, 160, 160, 160);
	}

	private static void drawCloudLayer(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat,
	                                   double camX, double camY, double camZ, long time,
	                                   float phase, float heightAboveCam, float alpha, int quads,
	                                   int r, int g, int b) {
		java.util.Random rnd = new java.util.Random(998244353L + (long) (phase * 10000));
		double scroll = (time * 0.015 + phase * 1000.0);
		int baseA = (int) (255 * alpha);
		int c = 160; // grey (default, but will use r, g, b if provided)

		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < quads; i++) {
			double x = camX + (rnd.nextDouble() - 0.5) * 260.0 + Math.sin(scroll + i) * 18.0;
			double z = camZ + (rnd.nextDouble() - 0.5) * 260.0 + Math.cos(scroll + i * 0.7) * 18.0;
			double y = camY + heightAboveCam + (rnd.nextDouble() - 0.5) * 7.0;
			float s = 18.0f + rnd.nextFloat() * 24.0f;
			int a = baseA - rnd.nextInt(50);
			if (a < 35) a = 35;

			buffer.vertex(mat, (float) (x - s), (float) y, (float) (z - s)).color(r, g, b, a).next();
			buffer.vertex(mat, (float) (x + s), (float) y, (float) (z - s)).color(r, g, b, a).next();
			buffer.vertex(mat, (float) (x + s), (float) y, (float) (z + s)).color(r, g, b, a).next();
			buffer.vertex(mat, (float) (x - s), (float) y, (float) (z + s)).color(r, g, b, a).next();
		}
		tessellator.draw();
	}

	/**
	 * Simple starfield sky renderer (black sky + stars), optionally with a planet disk.
	 * Planet disk is a textured quad, anchored to the view (good enough for “giant visible in sky”).
	 */
	private static void registerStarSky(net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey, long starSeed, Identifier planetTexture, float sunSize, int skyTopColor, int skyBottomColor, int starCount, float planetDiskSizeFactor) {
		DimensionRenderingRegistry.registerSkyRenderer(worldKey, (WorldRenderContext context) -> {
			RenderSystem.depthMask(false);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.disableCull();
			RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
			RenderSystem.setShader(GameRenderer::getPositionColorProgram);

			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder buffer = tessellator.getBuffer();

			context.matrixStack().push();

			GcSkyMath.alignSkyToWorld(context.matrixStack(), context.camera());
			Matrix4f mat = context.matrixStack().peek().getPositionMatrix();
			net.minecraft.client.world.ClientWorld world = context.world();
			
			// Use dayTime modulo 24000 to avoid float precision jitter and to match vanilla day/night.
			// Using raw world.getTimeOfDay() (long ticks since world start) can cause visible "jumping"
			// because float loses lower bits for large values.
			long dayTime = world.getTimeOfDay() % 24000L;
			float tDay = dayTime / 24000.0f; // 0..1
			// Same phase as Moon sky / vanilla-style celestial angle (was raw tDay*2π, which misaligned day/night vs sun position).
			float sunAngle = (float) (tDay * 2.0 * Math.PI - Math.PI / 2.0);
			float sunHeight = (float) Math.sin(sunAngle);
			boolean isMercury = worldKey.equals(GCDimensions.MERCURY_WORLD);
			// For Mercury: make daytime noticeably bright even when the sun is still low.
			float dayFactor = isMercury
					? net.minecraft.util.math.MathHelper.clamp(sunHeight * 0.90f + 0.20f, 0.0f, 1.0f)
					: 0.0f;

			// Sky background as a sphere (prevents "inside a box" look)
			RenderSystem.disableDepthTest();
			// For near-vacuum skies keep gradient minimal to avoid banding
			boolean nearVacuum = (skyTopColor == SKY_BLACK_TOP && skyBottomColor == SKY_BLACK_BOTTOM);
			int top;
			int bottom;
			if (isMercury) {
				// Mercury day/night: day -> bright grey, night -> black.
				top = lerpColor(SKY_BLACK_TOP, skyTopColor, dayFactor);
				bottom = lerpColor(SKY_BLACK_TOP, skyBottomColor, dayFactor);
			} else {
				top = nearVacuum ? SKY_BLACK_TOP : skyTopColor;
				bottom = nearVacuum ? SKY_BLACK_TOP : skyBottomColor;
			}
			drawSkySphere(buffer, tessellator, mat, top, bottom, 128, 64);
			RenderSystem.enableDepthTest();

			// Stars (galactic-map style, square pixels with color tints)
			int starAlpha = isMercury ? (int) (255 * (1.0f - dayFactor)) : 255;
			RenderSystem.disableDepthTest();
			drawSquareStars(buffer, tessellator, mat, starSeed, starCount, starAlpha);
			RenderSystem.enableDepthTest();

			// Sun (size depends on distance)
			float sunDistance = SKY_RADIUS;
			float sunX = (float) (Math.cos(sunAngle) * sunDistance);
			float sunY = (float) (Math.sin(sunAngle) * sunDistance);
			float sunZ = 0.0f;

			int sunAlpha = isMercury ? (int) (255 * dayFactor) : 255;
			if (sunAlpha > 0) {
				float sunSizeScaled = sunSize * SKY_SCALE;

				if (isMercury) {
					// Our custom Mercury sun (bright square glow + core), no texture dependency.
					int mercuryAlpha = Math.max(72, sunAlpha);
					int core = Math.min(255, Math.max(200, (int) (230 + (sunSize - BASE_SUN_SIZE) * 2.0f)));
					int glow = Math.min(255, Math.max(140, core - 45));
					RenderSystem.setShader(GameRenderer::getPositionColorProgram);
					buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
					float glowOuter = sunSizeScaled * 1.3f;
					for (int layer = 6; layer >= 0; layer--) {
						float lt = (float) layer / 6;
						float lr = glowOuter * lt + sunSizeScaled * 0.05f;
						int ga = (int) (mercuryAlpha * (1.0f - lt * 0.7f));
						ga = Math.min(255, Math.max(0, ga));
						buffer.vertex(mat, sunX - lr, sunY - lr, sunZ).color(255, glow, 120, ga).next();
						buffer.vertex(mat, sunX + lr, sunY - lr, sunZ).color(255, glow, 120, ga).next();
						buffer.vertex(mat, sunX + lr, sunY + lr, sunZ).color(255, glow, 120, ga).next();
						buffer.vertex(mat, sunX - lr, sunY + lr, sunZ).color(255, glow, 120, ga).next();
					}
					float coreSz = sunSizeScaled * 0.6f;
					buffer.vertex(mat, sunX - coreSz, sunY - coreSz, sunZ).color(255, 255, core, mercuryAlpha).next();
					buffer.vertex(mat, sunX + coreSz, sunY - coreSz, sunZ).color(255, 255, core, mercuryAlpha).next();
					buffer.vertex(mat, sunX + coreSz, sunY + coreSz, sunZ).color(255, 255, core, mercuryAlpha).next();
					buffer.vertex(mat, sunX - coreSz, sunY + coreSz, sunZ).color(255, 255, core, mercuryAlpha).next();
					tessellator.draw();
				} else {
					try {
						int core = Math.min(255, Math.max(180, (int) (220 + (sunSize - BASE_SUN_SIZE) * 2.0f)));
						int glow = Math.min(255, Math.max(120, core - 40));
						RenderSystem.setShader(GameRenderer::getPositionColorProgram);
						buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
						float glowOuter = sunSizeScaled * 1.3f;
						for (int layer = 6; layer >= 0; layer--) {
							float lt = (float) layer / 6;
							float lr = glowOuter * lt + sunSizeScaled * 0.05f;
							int ga = (int) (sunAlpha * (1.0f - lt * 0.7f));
							ga = Math.min(255, Math.max(0, ga));
							buffer.vertex(mat, sunX - lr, sunY - lr, sunZ).color(255, glow, 120, ga).next();
							buffer.vertex(mat, sunX + lr, sunY - lr, sunZ).color(255, glow, 120, ga).next();
							buffer.vertex(mat, sunX + lr, sunY + lr, sunZ).color(255, glow, 120, ga).next();
							buffer.vertex(mat, sunX - lr, sunY + lr, sunZ).color(255, glow, 120, ga).next();
						}
						float coreSz = sunSizeScaled * 0.6f;
						buffer.vertex(mat, sunX - coreSz, sunY - coreSz, sunZ).color(255, 255, core, sunAlpha).next();
						buffer.vertex(mat, sunX + coreSz, sunY - coreSz, sunZ).color(255, 255, core, sunAlpha).next();
						buffer.vertex(mat, sunX + coreSz, sunY + coreSz, sunZ).color(255, 255, core, sunAlpha).next();
						buffer.vertex(mat, sunX - coreSz, sunY + coreSz, sunZ).color(255, 255, core, sunAlpha).next();
						tessellator.draw();
					} catch (Exception ignored) {
						// skip colored sun
					}
				}
			}

			// Parent gas giant disk (optional) - galactic-map style gradient sphere
			if (planetTexture != null && planetDiskSizeFactor > 0.0f) {
				try {
					// Fixed position in the sky — one opaque square (GUI cube icon), no ellipse rings
					float cx = 35.0f;
					float cy = 25.0f;
					float cz = -SKY_RADIUS * 0.9f;
					float pSize = SKY_RADIUS * planetDiskSizeFactor;
					drawTexturedDisk(mat, tessellator, buffer, planetTexture, cx, cy, cz, pSize, 1.0f, 255);
				} catch (Exception ignored) {
					// fallback: skip disk
				}
			}

			RenderSystem.enableDepthTest();
			context.matrixStack().pop();

			RenderSystem.disableBlend();
			RenderSystem.enableCull();
			RenderSystem.depthMask(true);
		});
	}

	/**
	 * Draws square-pixel stars on the sky sphere, matching the galactic-map style.
	 * Stars have color tints: white, blue, yellow, orange (like DestinationScreen).
	 */
	private static void drawSquareStars(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat,
	                                    long starSeed, int starCount, int alphaOverride) {
		java.util.Random rng = new java.util.Random(starSeed);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < starCount; i++) {
			rng.setSeed(starSeed + i * 1000L);
			double theta = rng.nextDouble() * 2.0 * Math.PI;
			double phi = Math.acos(2.0 * rng.nextDouble() - 1.0);
			double radius = SKY_RADIUS;
			float x = (float) (radius * Math.sin(phi) * Math.cos(theta));
			float y = (float) (radius * Math.sin(phi) * Math.sin(theta));
			float z = (float) (radius * Math.cos(phi));
			int baseBrightness = rng.nextInt(180) + 120;
			float size = (rng.nextInt(3) + 2) * 0.25f * SKY_SCALE * STAR_SIZE_FACTOR;
			int tint = rng.nextInt(5); // 0,1=white 2=blue 3=yellow 4=orange
			int r, g, b;
			switch (tint) {
				case 2:  r = (int)(baseBrightness * 0.70f); g = (int)(baseBrightness * 0.85f); b = baseBrightness; break;
				case 3:  r = baseBrightness; g = baseBrightness; b = (int)(baseBrightness * 0.55f); break;
				case 4:  r = baseBrightness; g = (int)(baseBrightness * 0.65f); b = (int)(baseBrightness * 0.35f); break;
				default: r = g = b = baseBrightness; break;
			}
			r = Math.min(255, r); g = Math.min(255, g); b = Math.min(255, b);
			int alpha = alphaOverride >= 0 ? alphaOverride : 255;
			buffer.vertex(mat, x - size, y - size, z).color(r, g, b, alpha).next();
			buffer.vertex(mat, x + size, y - size, z).color(r, g, b, alpha).next();
			buffer.vertex(mat, x + size, y + size, z).color(r, g, b, alpha).next();
			buffer.vertex(mat, x - size, y + size, z).color(r, g, b, alpha).next();
		}
		tessellator.draw();
	}

	private static int lerpColor(int fromArgb, int toArgb, float t) {
		t = net.minecraft.util.math.MathHelper.clamp(t, 0.0f, 1.0f);
		int fa = (fromArgb >>> 24) & 0xFF;
		int fr = (fromArgb >>> 16) & 0xFF;
		int fg = (fromArgb >>> 8) & 0xFF;
		int fb = fromArgb & 0xFF;

		int ta = (toArgb >>> 24) & 0xFF;
		int tr = (toArgb >>> 16) & 0xFF;
		int tg = (toArgb >>> 8) & 0xFF;
		int tb = toArgb & 0xFF;

		int a = (int) (fa + (ta - fa) * t);
		int r = (int) (fr + (tr - fr) * t);
		int g = (int) (fg + (tg - fg) * t);
		int b = (int) (fb + (tb - fb) * t);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	/**
	 * Mars sky: dusty atmosphere + stars + sun + Phobos/Deimos.
	 */
	private static void registerMarsSky() {
		DimensionRenderingRegistry.registerSkyRenderer(GCDimensions.MARS_WORLD, (WorldRenderContext context) -> {
			RenderSystem.depthMask(false);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.disableCull();

			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder buffer = tessellator.getBuffer();

			context.matrixStack().push();

			GcSkyMath.alignSkyToWorld(context.matrixStack(), context.camera());

			Matrix4f mat = context.matrixStack().peek().getPositionMatrix();

			// Atmosphere sphere
			RenderSystem.disableDepthTest();
			drawSkySphere(buffer, tessellator, mat, SKY_MARS_TOP, SKY_MARS_BOTTOM, 192, 96);

			// Stars: fewer due to dusty atmosphere (galactic-map style, square pixels)
			drawSquareStars(buffer, tessellator, mat, 22345L, 1400, -1);

			// Sun: smaller than Earth - square quads (galactic-map style)
			net.minecraft.client.world.ClientWorld world = context.world();
			float timeOfDay = world.getTimeOfDay();
			float sunAngle = (float) (timeOfDay * 2.0 * Math.PI - Math.PI / 2.0);
			float sunDistance = SKY_RADIUS;
			float sunX = (float) (Math.cos(sunAngle) * sunDistance);
			float sunY = (float) (Math.sin(sunAngle) * sunDistance);
			float sunZ = 0.0f;
			float sunSize = BASE_SUN_SIZE * 0.75f * SKY_SCALE;

			RenderSystem.setShader(GameRenderer::getPositionColorProgram);
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			float glowOuter = sunSize * 1.3f;
			for (int layer = 6; layer >= 0; layer--) {
				float lt = (float) layer / 6;
				float lr = glowOuter * lt + sunSize * 0.05f;
				int ga = (int) (255 * (1.0f - lt * 0.7f));
				buffer.vertex(mat, sunX - lr, sunY - lr, sunZ).color(255, 255, 210, ga).next();
				buffer.vertex(mat, sunX + lr, sunY - lr, sunZ).color(255, 255, 210, ga).next();
				buffer.vertex(mat, sunX + lr, sunY + lr, sunZ).color(255, 255, 210, ga).next();
				buffer.vertex(mat, sunX - lr, sunY + lr, sunZ).color(255, 255, 210, ga).next();
			}
			float marsCoreSize = sunSize * 0.5f;
			buffer.vertex(mat, sunX - marsCoreSize, sunY - marsCoreSize, sunZ).color(255, 255, 250, 255).next();
			buffer.vertex(mat, sunX + marsCoreSize, sunY - marsCoreSize, sunZ).color(255, 255, 250, 255).next();
			buffer.vertex(mat, sunX + marsCoreSize, sunY + marsCoreSize, sunZ).color(255, 255, 250, 255).next();
			buffer.vertex(mat, sunX - marsCoreSize, sunY + marsCoreSize, sunZ).color(255, 255, 250, 255).next();
			tessellator.draw();

			// Phobos (fast, larger) & Deimos (slower, smaller) — keep them high enough to see
			float t = (float) (world.getTime() / 24000.0);
			float phobosAngle = (float) (t * 2.0 * Math.PI * 48.0);
			float deimosAngle = (float) (t * 2.0 * Math.PI * 20.0 + 0.8);
			float moonDistance = SKY_RADIUS * 0.88f;

			float phobosX = (float) (Math.cos(phobosAngle) * moonDistance);
			float phobosY = (float) (Math.abs(Math.sin(phobosAngle)) * moonDistance) * 0.55f + SKY_RADIUS * 0.28f;
			float phobosZ = -SKY_RADIUS * 0.18f;
			float phobosSize = SKY_RADIUS * 0.095f;

			float deimosX = (float) (Math.cos(deimosAngle) * moonDistance);
			float deimosY = (float) (Math.abs(Math.sin(deimosAngle)) * moonDistance) * 0.48f + SKY_RADIUS * 0.34f;
			float deimosZ = -SKY_RADIUS * 0.26f;
			float deimosSize = SKY_RADIUS * 0.055f;

			drawTexturedDisk(mat, tessellator, buffer, TEX_PHOBOS, phobosX, phobosY, phobosZ, phobosSize, 1.0f, 255);
			drawTexturedDisk(mat, tessellator, buffer, TEX_DEIMOS, deimosX, deimosY, deimosZ, deimosSize, 1.0f, 255);

			RenderSystem.enableDepthTest();
			context.matrixStack().pop();

			RenderSystem.disableBlend();
			RenderSystem.enableCull();
			RenderSystem.depthMask(true);
		});
	}

	/**
	 * Draws a shaded sky sphere using lat/long tessellation.
	 * This avoids the visible "walls" that happen when using a small number of vertical quads.
	 */
	private static void drawSkySphere(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat, int topColor, int bottomColor, int lonSegments, int latSegments) {
		int tr = (topColor >> 16) & 0xFF;
		int tg = (topColor >> 8) & 0xFF;
		int tb = topColor & 0xFF;
		int br = (bottomColor >> 16) & 0xFF;
		int bg = (bottomColor >> 8) & 0xFF;
		int bb = bottomColor & 0xFF;

		// latitude from -pi/2 (bottom) to +pi/2 (top)
		for (int lat = 0; lat < latSegments; lat++) {
			double v0 = (double) lat / latSegments;
			double v1 = (double) (lat + 1) / latSegments;
			double phi0 = (v0 - 0.5) * Math.PI;
			double phi1 = (v1 - 0.5) * Math.PI;

			float y0 = (float) (Math.sin(phi0) * SKY_RADIUS);
			float y1 = (float) (Math.sin(phi1) * SKY_RADIUS);
			float r0 = (float) (Math.cos(phi0) * SKY_RADIUS);
			float r1 = (float) (Math.cos(phi1) * SKY_RADIUS);

			float t0 = (float) ((y0 / SKY_RADIUS + 1.0) * 0.5); // 0..1
			float t1 = (float) ((y1 / SKY_RADIUS + 1.0) * 0.5);
			int c0r = (int) (br + (tr - br) * t0);
			int c0g = (int) (bg + (tg - bg) * t0);
			int c0b = (int) (bb + (tb - bb) * t0);
			int c1r = (int) (br + (tr - br) * t1);
			int c1g = (int) (bg + (tg - bg) * t1);
			int c1b = (int) (bb + (tb - bb) * t1);

			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			for (int lon = 0; lon < lonSegments; lon++) {
				double u0 = (double) lon / lonSegments;
				double u1 = (double) (lon + 1) / lonSegments;
				double theta0 = u0 * Math.PI * 2.0;
				double theta1 = u1 * Math.PI * 2.0;

				float x00 = (float) (Math.cos(theta0) * r0);
				float z00 = (float) (Math.sin(theta0) * r0);
				float x01 = (float) (Math.cos(theta1) * r0);
				float z01 = (float) (Math.sin(theta1) * r0);

				float x10 = (float) (Math.cos(theta0) * r1);
				float z10 = (float) (Math.sin(theta0) * r1);
				float x11 = (float) (Math.cos(theta1) * r1);
				float z11 = (float) (Math.sin(theta1) * r1);

				// quad between (phi0,phi1) and (theta0,theta1)
				buffer.vertex(mat, x00, y0, z00).color(c0r, c0g, c0b, 255).next();
				buffer.vertex(mat, x01, y0, z01).color(c0r, c0g, c0b, 255).next();
				buffer.vertex(mat, x11, y1, z11).color(c1r, c1g, c1b, 255).next();
				buffer.vertex(mat, x10, y1, z10).color(c1r, c1g, c1b, 255).next();
			}
			tessellator.draw();
		}
	}

	/**
	 * Draws a textured disk (quad) in the sky.
	 */
	private static void drawTexturedDisk(Matrix4f mat, Tessellator tessellator, BufferBuilder buffer, Identifier tex, float cx, float cy, float cz, float size, float brightness, int alpha) {
		try {
			// Do not require ResourceManager#getResource: core assets (e.g. vanilla sun) are not always visible to that lookup the same way during sky render.
			RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
			RenderSystem.setShaderTexture(0, tex);
			int c = Math.min(255, Math.max(0, (int) (255 * brightness)));
			int a = Math.min(255, Math.max(0, alpha));
			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
			buffer.vertex(mat, cx - size, cy - size, cz).texture(0.0f, 1.0f).color(c, c, c, a).next();
			buffer.vertex(mat, cx + size, cy - size, cz).texture(1.0f, 1.0f).color(c, c, c, a).next();
			buffer.vertex(mat, cx + size, cy + size, cz).texture(1.0f, 0.0f).color(c, c, c, a).next();
			buffer.vertex(mat, cx - size, cy + size, cz).texture(0.0f, 0.0f).color(c, c, c, a).next();
			tessellator.draw();
		} catch (Exception ignored) {
			// skip texture disk
		}
	}

	/**
	 * Renders sky with binary star system (Alpha Centauri A and B).
	 * Primary star is larger and brighter, secondary star is visible in the sky.
	 */
	private static void registerBinaryStarSky(net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey, 
	                                          long starSeed, int skyTopColor, int skyBottomColor, int starCount,
	                                          float primarySunSize, int primarySunColorR, int primarySunColorG, int primarySunColorB,
	                                          float secondarySunSize, int secondarySunColorR, int secondarySunColorG, int secondarySunColorB,
	                                          float secondarySunOffsetAngle) {
		DimensionRenderingRegistry.registerSkyRenderer(worldKey, (WorldRenderContext context) -> {
			RenderSystem.depthMask(false);
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
			RenderSystem.disableCull();
			RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
			RenderSystem.setShader(GameRenderer::getPositionColorProgram);

			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder buffer = tessellator.getBuffer();

			context.matrixStack().push();

			GcSkyMath.alignSkyToWorld(context.matrixStack(), context.camera());

			// Get time of day for sky rotation
			float timeOfDay = 0.0f;
			try {
				net.minecraft.client.world.ClientWorld world = context.world();
				timeOfDay = world.getTimeOfDay();
			} catch (Exception ignored) {
				// Use default time if world is not available
			}

			// Sidereal spin in world space (camera already cancelled)
			float skyRotation = (float) (timeOfDay * 2.0 * Math.PI - Math.PI / 2.0);
			org.joml.Quaternionf skyRotQuat = new org.joml.Quaternionf().rotateY(skyRotation);
			context.matrixStack().multiply(skyRotQuat);

			Matrix4f mat = context.matrixStack().peek().getPositionMatrix();

			// Sky background as a sphere
			RenderSystem.disableDepthTest();
			drawSkySphere(buffer, tessellator, mat, skyTopColor, skyBottomColor, 192, 96);
			RenderSystem.enableDepthTest();

			// Stars (galactic-map style, square pixels with color tints)
			RenderSystem.disableDepthTest();
			drawSquareStars(buffer, tessellator, mat, starSeed, starCount, -1);
			RenderSystem.enableDepthTest();

			// Primary star (main sun) - square quads (galactic-map style, not 3D sphere)
			try {
				float sunDistance = SKY_RADIUS;
				float sunX = sunDistance;
				float sunY = 0.0f;
				float sunZ = 0.0f;
				float sunSize = primarySunSize * SKY_SCALE;

				RenderSystem.setShader(GameRenderer::getPositionColorProgram);
				RenderSystem.disableDepthTest();
				buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
				// Primary star glow layers (concentric squares)
				float glowP = sunSize * 1.3f;
				for (int layer = 6; layer >= 0; layer--) {
					float lt = (float) layer / 6;
					float lr = glowP * lt + sunSize * 0.05f;
					int ga = (int) (255 * (1.0f - lt * 0.7f));
					buffer.vertex(mat, sunX - lr, sunY - lr, sunZ).color(primarySunColorR, primarySunColorG, primarySunColorB, ga).next();
					buffer.vertex(mat, sunX + lr, sunY - lr, sunZ).color(primarySunColorR, primarySunColorG, primarySunColorB, ga).next();
					buffer.vertex(mat, sunX + lr, sunY + lr, sunZ).color(primarySunColorR, primarySunColorG, primarySunColorB, ga).next();
					buffer.vertex(mat, sunX - lr, sunY + lr, sunZ).color(primarySunColorR, primarySunColorG, primarySunColorB, ga).next();
				}
				// Primary star bright core
				float coreP = sunSize * 0.5f;
				int pcr = Math.min(255, primarySunColorR + 40);
				int pcg = Math.min(255, primarySunColorG + 40);
				int pcb = Math.min(255, primarySunColorB + 40);
				buffer.vertex(mat, sunX - coreP, sunY - coreP, sunZ).color(pcr, pcg, pcb, 255).next();
				buffer.vertex(mat, sunX + coreP, sunY - coreP, sunZ).color(pcr, pcg, pcb, 255).next();
				buffer.vertex(mat, sunX + coreP, sunY + coreP, sunZ).color(pcr, pcg, pcb, 255).next();
				buffer.vertex(mat, sunX - coreP, sunY + coreP, sunZ).color(pcr, pcg, pcb, 255).next();
				tessellator.draw();

				// Secondary star (binary companion) - square quads
				float secondaryX = (float) (Math.cos(secondarySunOffsetAngle) * sunDistance);
				float secondaryY = (float) (Math.sin(secondarySunOffsetAngle) * sunDistance);
				float secondaryZ = 0.0f;
				float secSize = secondarySunSize * SKY_SCALE;

				buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
				float glowS = secSize * 1.3f;
				for (int layer = 6; layer >= 0; layer--) {
					float lt = (float) layer / 6;
					float lr = glowS * lt + secSize * 0.05f;
					int ga = (int) (255 * (1.0f - lt * 0.7f));
					buffer.vertex(mat, secondaryX - lr, secondaryY - lr, secondaryZ).color(secondarySunColorR, secondarySunColorG, secondarySunColorB, ga).next();
					buffer.vertex(mat, secondaryX + lr, secondaryY - lr, secondaryZ).color(secondarySunColorR, secondarySunColorG, secondarySunColorB, ga).next();
					buffer.vertex(mat, secondaryX + lr, secondaryY + lr, secondaryZ).color(secondarySunColorR, secondarySunColorG, secondarySunColorB, ga).next();
					buffer.vertex(mat, secondaryX - lr, secondaryY + lr, secondaryZ).color(secondarySunColorR, secondarySunColorG, secondarySunColorB, ga).next();
				}
				// Secondary star bright core
				float coreS = secSize * 0.5f;
				int scr = Math.min(255, secondarySunColorR + 40);
				int scg = Math.min(255, secondarySunColorG + 40);
				int scb = Math.min(255, secondarySunColorB + 40);
				buffer.vertex(mat, secondaryX - coreS, secondaryY - coreS, secondaryZ).color(scr, scg, scb, 255).next();
				buffer.vertex(mat, secondaryX + coreS, secondaryY - coreS, secondaryZ).color(scr, scg, scb, 255).next();
				buffer.vertex(mat, secondaryX + coreS, secondaryY + coreS, secondaryZ).color(scr, scg, scb, 255).next();
				buffer.vertex(mat, secondaryX - coreS, secondaryY + coreS, secondaryZ).color(scr, scg, scb, 255).next();
				tessellator.draw();
			} catch (Exception ignored) {
				// skip stars
			}

			RenderSystem.enableDepthTest();
			context.matrixStack().pop();

			RenderSystem.disableBlend();
			RenderSystem.enableCull();
			RenderSystem.depthMask(true);
		});
	}

	/**
	 * Registers sky renderers for all Alpha Centauri planets.
	 * Binary star system: Alpha Centauri A (G2V, yellow-white) and Alpha Centauri B (K1V, orange).
	 */
	private static void registerAlphaCentauriSkies() {
		// Disable clouds for all Alpha Centauri planets
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.ALPHA_CENTAURI_A_B_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.ALPHA_CENTAURI_A_C_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.ALPHA_CENTAURI_A_D_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.ALPHA_CENTAURI_B_B_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.ALPHA_CENTAURI_B_C_WORLD, (WorldRenderContext context) -> {});

		// Alpha Centauri A b - habitable zone, Earth-like (G-star primary, K-star secondary visible)
		registerBinaryStarSky(GCDimensions.ALPHA_CENTAURI_A_B_WORLD, 92345L, SKY_ALPHA_CEN_A_B_TOP, SKY_ALPHA_CEN_A_B_BOTTOM, 1800,
			BASE_SUN_SIZE * 1.15f, 255, 255, 230,  // Alpha Cen A: yellow-white (G2V)
			BASE_SUN_SIZE * 0.75f, 255, 180, 100,  // Alpha Cen B: orange (K1V)
			(float) (Math.PI * 0.3));  // Secondary star offset angle

		// Alpha Centauri A c - hot inner planet
		registerBinaryStarSky(GCDimensions.ALPHA_CENTAURI_A_C_WORLD, 92346L, SKY_ALPHA_CEN_A_C_TOP, SKY_ALPHA_CEN_A_C_BOTTOM, 1600,
			BASE_SUN_SIZE * 1.25f, 255, 200, 120,  // Alpha Cen A: larger, more orange due to heat
			BASE_SUN_SIZE * 0.80f, 255, 160, 80,   // Alpha Cen B: darker orange
			(float) (Math.PI * 0.3));

		// Alpha Centauri A d - cold outer planet
		registerBinaryStarSky(GCDimensions.ALPHA_CENTAURI_A_D_WORLD, 92347L, SKY_ALPHA_CEN_A_D_TOP, SKY_ALPHA_CEN_A_D_BOTTOM, 2400,
			BASE_SUN_SIZE * 0.85f, 200, 220, 255,  // Alpha Cen A: smaller, bluer due to distance
			BASE_SUN_SIZE * 0.55f, 200, 150, 100,   // Alpha Cen B: dimmer
			(float) (Math.PI * 0.3));

		// Alpha Centauri B b - habitable zone (K-star primary, G-star secondary visible)
		registerBinaryStarSky(GCDimensions.ALPHA_CENTAURI_B_B_WORLD, 92348L, SKY_ALPHA_CEN_B_B_TOP, SKY_ALPHA_CEN_B_B_BOTTOM, 1800,
			BASE_SUN_SIZE * 0.90f, 255, 180, 100,   // Alpha Cen B: orange (K1V) - primary
			BASE_SUN_SIZE * 1.10f, 255, 250, 220,   // Alpha Cen A: yellow-white (G2V) - secondary
			(float) (Math.PI * 0.3));

		// Alpha Centauri B c - very hot inner planet
		registerBinaryStarSky(GCDimensions.ALPHA_CENTAURI_B_C_WORLD, 92349L, SKY_ALPHA_CEN_B_C_TOP, SKY_ALPHA_CEN_B_C_BOTTOM, 1600,
			BASE_SUN_SIZE * 1.05f, 255, 150, 80,    // Alpha Cen B: red-orange (very hot)
			BASE_SUN_SIZE * 1.20f, 255, 240, 200,   // Alpha Cen A: bright yellow-white
			(float) (Math.PI * 0.3));
	}

	/**
	 * Registers sky renderers for ocean world exoplanets.
	 * Each planet has unique sky colors and star properties based on their host star.
	 */
	private static void registerOceanWorldSkies() {
		// Disable clouds for ocean worlds (except those with dense atmospheres)
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.KEPLER_22B_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.KEPLER_138B_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.KEPLER_138C_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.KEPLER_138D_WORLD, (WorldRenderContext context) -> {});
		// K2-18b / GJ 1214b: use standard Minecraft clouds (no custom renderer) per request
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.K2_18C_WORLD, (WorldRenderContext context) -> {});
		DimensionRenderingRegistry.registerCloudRenderer(GCDimensions.TOI_1452B_WORLD, (WorldRenderContext context) -> {});

		// Kepler-22b - ocean world, G-type star (yellow-white, like Sun)
		registerStarSky(GCDimensions.KEPLER_22B_WORLD, 102345L, null, BASE_SUN_SIZE * 1.0f, SKY_OCEAN_TOP, SKY_OCEAN_BOTTOM, 2000, 0.0f);

		// Kepler-138 b - water world, M-type star (red dwarf, smaller/cooler)
		registerStarSky(GCDimensions.KEPLER_138B_WORLD, 102345L, null, BASE_SUN_SIZE * 0.55f, SKY_OCEAN_TOP, SKY_OCEAN_BOTTOM, 2200, 0.0f);

		// Kepler-138 c - water world, M-type star (red dwarf, smaller/cooler)
		registerStarSky(GCDimensions.KEPLER_138C_WORLD, 102346L, null, BASE_SUN_SIZE * 0.55f, SKY_OCEAN_TOP, SKY_OCEAN_BOTTOM, 2200, 0.0f);

		// Kepler-138 d - water world, M-type star
		registerStarSky(GCDimensions.KEPLER_138D_WORLD, 102347L, null, BASE_SUN_SIZE * 0.55f, SKY_OCEAN_TOP, SKY_OCEAN_BOTTOM, 2200, 0.0f);

		// K2-18 b - Hycean (ocean + dense atmosphere), M-type star
		registerStarSky(GCDimensions.K2_18B_WORLD, 102348L, null, BASE_SUN_SIZE * 0.50f, SKY_HYCEAN_TOP, SKY_HYCEAN_BOTTOM, 1800, 0.0f);

		// K2-18 c - water world, M-type star
		registerStarSky(GCDimensions.K2_18C_WORLD, 102351L, null, BASE_SUN_SIZE * 0.50f, SKY_OCEAN_TOP, SKY_OCEAN_BOTTOM, 2200, 0.0f);

		// GJ 1214 b - mini-Neptune (water-gas, thick clouds), M-type star
		registerStarSky(GCDimensions.GJ_1214B_WORLD, 102349L, null, BASE_SUN_SIZE * 0.48f, SKY_MINI_NEPTUNE_TOP, SKY_MINI_NEPTUNE_BOTTOM, 1600, 0.0f);

		// TOI-1452 b - water world, M-type star
		registerStarSky(GCDimensions.TOI_1452B_WORLD, 102350L, null, BASE_SUN_SIZE * 0.52f, SKY_OCEAN_TOP, SKY_OCEAN_BOTTOM, 2200, 0.0f);
	}

	/**
	 * Renders dense atmosphere clouds for Hycean/mini-Neptune planets.
	 * Thick, swirling cloud layers with blue-gray tint.
	 */
	private static void renderDenseAtmosphereClouds(WorldRenderContext context) {
		net.minecraft.client.world.ClientWorld world = context.world();
		net.minecraft.client.render.Camera camera = context.camera();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		var matrices = context.matrixStack();
		matrices.push();

		double camX = camera.getPos().x;
		double camY = camera.getPos().y;
		double camZ = camera.getPos().z;
		matrices.translate(-camX, -camY, -camZ);

		Matrix4f mat = matrices.peek().getPositionMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		long time = world.getTime();
		// Dense cloud layers - blue-gray tinted (for Hycean/mini-Neptune)
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.0f, 140.0f, 0.45f, 180, 120, 140, 160);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.3f, 150.0f, 0.40f, 160, 110, 130, 150);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.6f, 160.0f, 0.35f, 140, 100, 120, 140);

		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}

	/**
	 * Europa: light white/blue clouds (ice moon with thin atmosphere).
	 * Europa has a thin atmosphere with water vapor and ice particles.
	 */
	private static void renderEuropaClouds(WorldRenderContext context) {
		net.minecraft.client.world.ClientWorld world = context.world();
		net.minecraft.client.render.Camera camera = context.camera();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		var matrices = context.matrixStack();
		matrices.push();

		double camX = camera.getPos().x;
		double camY = camera.getPos().y;
		double camZ = camera.getPos().z;
		matrices.translate(-camX, -camY, -camZ);

		Matrix4f mat = matrices.peek().getPositionMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		long time = world.getTime();
		// Light cloud layers - white/light blue tinted (for Europa's ice atmosphere)
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.0f, 130.0f, 0.25f, 120, 200, 220, 240);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.4f, 135.0f, 0.22f, 100, 190, 210, 235);
		drawCloudLayer(buffer, tessellator, mat, camX, camY, camZ, time, 0.8f, 140.0f, 0.18f, 80, 180, 200, 230);

		matrices.pop();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}
}


