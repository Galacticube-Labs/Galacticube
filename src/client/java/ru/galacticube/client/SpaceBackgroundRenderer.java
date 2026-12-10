package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.GalacticubeMod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Shared Galacticube menu backdrop — same look as {@link CustomTitleScreen}:
 * deep-space gradient, nebulae, twinkling parallax stars, shooting star,
 * cube-planet orbit diorama, and the flying rocket.
 * Used by Select World / Multiplayer / Options via {@code ScreenBackgroundMixin}.
 */
public final class SpaceBackgroundRenderer {
	private static final Identifier ROCKET_TEXTURE = GalacticubeMod.id("textures/gui/rocket_menu_hi.png");
	private static final Identifier TEX_EARTH = GalacticubeMod.id("textures/gui/planet_earth.png");
	private static final Identifier TEX_MOON = GalacticubeMod.id("textures/gui/planet_moon.png");
	private static final Identifier TEX_MARS = GalacticubeMod.id("textures/gui/planet_mars.png");
	private static final Identifier TEX_JUPITER = GalacticubeMod.id("textures/gui/planet_jupiter.png");
	private static final Identifier TEX_SATURN = GalacticubeMod.id("textures/gui/planet_saturn.png");

	private static final int ROCKET_TEX_W = 128;
	private static final int ROCKET_TEX_H = 64;
	private static final int ROCKET_DRAW_W = 84;
	private static final int ROCKET_DRAW_H = 42;

	/** Soft dark veil for secondary menus (Select World, Options, …). */
	private static final int MENU_DIM = 0xA0080A14;

	/** [x, y, brightness, size, tint, depthLayer] */
	private static int[][] cachedStars;
	private static int cachedW, cachedH;
	private static int tick = 0;
	/** Prevents double-draw when both ScreenEvents and ScreenBackgroundMixin fire. */
	private static boolean drawnThisTick;
	private static boolean dimAppliedThisTick;
	/** Screen the backdrop was painted for. A new screen in the same tick must repaint. */
	private static Screen drawnFor;

	private static float smoothMouseX;
	private static float smoothMouseY;

	private static final List<PlanetHit> planetHits = new ArrayList<>(8);

	private record PlanetHit(String langKey, int x, int y, int size) {
		boolean contains(int mx, int my) {
			return mx >= x && my >= y && mx < x + size && my < y + size;
		}
	}

	private SpaceBackgroundRenderer() {}

	public static void tick() {
		tick++;
		drawnThisTick = false;
		dimAppliedThisTick = false;
		drawnFor = null;
	}

	/** Bright title / splash scene (no dim). */
	public static void render(DrawContext ctx, int w, int h) {
		render(ctx, w, h, false);
	}

	/**
	 * Full menu scene. Safe to call every frame from any menu screen
	 * (idempotent within the same client tick).
	 * <p>
	 * {@code dimmed} = secondary menus / confirm dialogs (Select World, experimental
	 * warning, Options, …): calm space only — no orbit cubes or rocket over the UI.
	 * Bright mode = title / splash with the full diorama.
	 */
	public static void render(DrawContext ctx, int w, int h, boolean dimmed) {
		if (w <= 0 || h <= 0) return;
		updateMouseParallax(w, h);
		float time = tick;

		Screen screen = MinecraftClient.getInstance().currentScreen;
		boolean sameScreen = drawnThisTick && drawnFor == screen && cachedW == w && cachedH == h;

		if (dimmed) {
			// Keep confirm / loading-adjacent dialogs readable: no cube diorama in the center.
			if (!(sameScreen && dimAppliedThisTick)) {
				drawnThisTick = true;
				drawnFor = screen;
				cachedW = w;
				cachedH = h;
				planetHits.clear();
				renderSpaceGradient(ctx, w, h);
				renderNebulae(ctx, w, h);
				renderStars(ctx, w, h, time);
				ctx.fill(0, 0, w, h, MENU_DIM);
				dimAppliedThisTick = true;
			} else if (!dimAppliedThisTick) {
				ctx.fill(0, 0, w, h, MENU_DIM);
				dimAppliedThisTick = true;
			}
			return;
		}

		if (!sameScreen) {
			drawnThisTick = true;
			drawnFor = screen;
			cachedW = w;
			cachedH = h;
			planetHits.clear();

			renderSpaceGradient(ctx, w, h);
			renderNebulae(ctx, w, h);
			renderStars(ctx, w, h, time);
			renderShootingStar(ctx, w, h, time);
			renderCubeOrbitDiorama(ctx, w, h, time);
			renderFlyingRocket(ctx, w, h, time);
		}
	}

	/** Hover tip for the cube diorama (main menu only). Front-most planet wins. */
	@Nullable
	public static Text getHoveredPlanetName(int mouseX, int mouseY) {
		for (int i = planetHits.size() - 1; i >= 0; i--) {
			PlanetHit hit = planetHits.get(i);
			if (hit.contains(mouseX, mouseY)) {
				return Text.translatable(hit.langKey);
			}
		}
		return null;
	}

	private static void updateMouseParallax(int w, int h) {
		MinecraftClient client = MinecraftClient.getInstance();
		double mx = client.mouse.getX() * w / Math.max(1, client.getWindow().getWidth());
		double my = client.mouse.getY() * h / Math.max(1, client.getWindow().getHeight());
		float targetMx = ((float) mx / w - 0.5f) * 2.0f;
		float targetMy = ((float) my / h - 0.5f) * 2.0f;
		smoothMouseX += (targetMx - smoothMouseX) * 0.08f;
		smoothMouseY += (targetMy - smoothMouseY) * 0.08f;
	}

	private static void renderSpaceGradient(DrawContext ctx, int w, int h) {
		ctx.fillGradient(0, 0, w, h / 2, 0xFF060B18, 0xFF090D1A);
		ctx.fillGradient(0, h / 2, w, h, 0xFF090D1A, 0xFF04060D);
	}

	private static void renderNebulae(DrawContext ctx, int w, int h) {
		int ox = (int) (-smoothMouseX * 8);
		int oy = (int) (-smoothMouseY * 5);
		nebulaGlow(ctx, (int) (w * 0.20) + ox, (int) (h * 0.25) + oy, 190, 110, 0x0A1A6BFF);
		nebulaGlow(ctx, (int) (w * 0.76) + ox, (int) (h * 0.56) + oy, 220, 140, 0x0CC85A28);
		nebulaGlow(ctx, (int) (w * 0.82) + ox, (int) (h * 0.18) + oy, 140, 80, 0x096030C0);
	}

	private static void nebulaGlow(DrawContext ctx, int cx, int cy, int rx, int ry, int color) {
		int baseA = (color >> 24) & 0xFF;
		int rgb = color & 0x00FFFFFF;
		int layers = 8;
		for (int i = 0; i < layers; i++) {
			float f = (float) i / layers;
			int cw = (int) (rx * (1.0f - f * 0.75f));
			int ch = (int) (ry * (1.0f - f * 0.75f));
			int a = Math.max(1, (int) (baseA * (1.0f - f)));
			ctx.fill(cx - cw, cy - ch, cx + cw, cy + ch, (a << 24) | rgb);
		}
	}

	private static void renderStars(DrawContext ctx, int w, int h, float time) {
		if (cachedStars == null || cachedW != w || cachedH != h) {
			regenerateStars(w, h);
		}
		for (int[] s : cachedStars) {
			int bx = s[0], by = s[1], brightness = s[2], size = s[3], tint = s[4], layer = s[5];
			int px = (int) (bx - smoothMouseX * layer * 4.5f);
			int py = (int) (by - smoothMouseY * layer * 3.0f);
			px = Math.floorMod(px, w);
			py = Math.floorMod(py, h);

			float twinkle = 0.62f + 0.38f * MathHelper.sin(time * 0.06f + bx * 0.37f + by * 0.61f);
			int b = Math.min(255, (int) (brightness * twinkle));

			int r, g, bl;
			switch (tint) {
				case 1 -> { r = (int) (b * 0.72f); g = (int) (b * 0.88f); bl = b; }
				case 2 -> { r = b; g = (int) (b * 0.94f); bl = (int) (b * 0.68f); }
				case 3 -> { r = b; g = (int) (b * 0.68f); bl = (int) (b * 0.42f); }
				default -> { r = g = bl = b; }
			}
			int color = 0xFF000000 | (r << 16) | (g << 8) | bl;
			ctx.fill(px, py, px + size, py + size, color);

			if (size == 2 && twinkle > 0.84f) {
				int ga = (int) (b * 0.24f);
				int gc = (ga << 24) | (r << 16) | (g << 8) | bl;
				ctx.fill(px - 1, py, px + size + 1, py + size, gc);
				ctx.fill(px, py - 1, px + size, py + size + 1, gc);
			}
		}
	}

	private static void renderShootingStar(DrawContext ctx, int w, int h, float time) {
		float cycle = time % 220.0f;
		if (cycle > 28.0f) return;
		float p = cycle / 28.0f;
		int seed = (int) (time / 220.0f);
		float startX = w * (0.25f + ((seed * 37) % 60) / 100.0f);
		float startY = h * (0.06f + ((seed * 23) % 28) / 100.0f);
		float headX = startX + p * 160.0f;
		float headY = startY + p * 68.0f;
		float fade = MathHelper.sin(p * MathHelper.PI);

		for (int i = 0; i < 12; i++) {
			float t = i / 12.0f;
			int sx = (int) (headX - t * 38.0f);
			int sy = (int) (headY - t * 16.0f);
			int a = (int) (fade * (1.0f - t) * 210);
			if (a <= 4) continue;
			int sz = i < 2 ? 2 : 1;
			ctx.fill(sx, sy, sx + sz, sy + sz, (a << 24) | 0xDDEEFF);
		}
	}

	private static void renderCubeOrbitDiorama(DrawContext ctx, int w, int h, float time) {
		boolean wide = w >= 480;
		// Nudge left of center-right so world-list panels don't fully cover it
		int cx = wide ? (int) (w * 0.72) : (int) (w * 0.78);
		int cy = wide ? (int) (h * 0.58) : (int) (h * 0.30);
		cx += (int) (smoothMouseX * 10);
		cy += (int) (smoothMouseY * 7);

		drawOrbitEllipse(ctx, cx, cy, 54, 24, 0x264A90E2);
		drawOrbitEllipse(ctx, cx, cy, 94, 42, 0x22D47842);
		drawOrbitEllipse(ctx, cx, cy, 134, 60, 0x1A68B8FF);

		int marsSize = wide ? 44 : 28;
		int marsBob = (int) (MathHelper.sin(time * 0.035f) * 2.5f);
		drawCubePlanet(ctx, TEX_MARS, cx, cy + marsBob, marsSize, 0x24E06B38, "gui.galacticube.destination.mars");

		double aEarth = time * 0.012 + 0.6;
		int ex = cx + (int) (Math.cos(aEarth) * 54);
		int ey = cy + (int) (Math.sin(aEarth) * 24);
		drawCubePlanet(ctx, TEX_EARTH, ex, ey, wide ? 20 : 14, 0x2248B8FF, "gui.galacticube.destination.earth");

		double aMoon = time * 0.045;
		int mx = ex + (int) (Math.cos(aMoon) * 18);
		int my = ey + (int) (Math.sin(aMoon) * 9);
		drawCubePlanet(ctx, TEX_MOON, mx, my, wide ? 9 : 7, 0x18CCCCCC, "gui.galacticube.destination.moon");

		double aJup = time * 0.008 + 2.7;
		int jx = cx + (int) (Math.cos(aJup) * 94);
		int jy = cy + (int) (Math.sin(aJup) * 42);
		drawCubePlanet(ctx, TEX_JUPITER, jx, jy, wide ? 24 : 16, 0x1CE0A868, "gui.galacticube.destination.jupiter");

		double aSat = time * 0.0055 + 4.9;
		int sx = cx + (int) (Math.cos(aSat) * 134);
		int sy = cy + (int) (Math.sin(aSat) * 60);
		drawCubePlanet(ctx, TEX_SATURN, sx, sy, wide ? 20 : 14, 0x1CE8C87A, "gui.galacticube.destination.saturn");
	}

	private static void drawOrbitEllipse(DrawContext ctx, int cx, int cy, int rx, int ry, int color) {
		int steps = 72;
		for (int i = 0; i < steps; i += 2) {
			double a = (Math.PI * 2.0 * i) / steps;
			int px = cx + (int) (Math.cos(a) * rx);
			int py = cy + (int) (Math.sin(a) * ry);
			ctx.fill(px, py, px + 1, py + 1, color);
		}
	}

	private static void drawCubePlanet(DrawContext ctx, Identifier tex, int cx, int cy, int size, int glowColor, String langKey) {
		int half = size / 2;
		int x = cx - half;
		int y = cy - half;
		ctx.fill(x - 3, y - 3, x + size + 3, y + size + 3, glowColor);
		ctx.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0x44000000);
		int dim = (tex != null && tex.getPath().endsWith("planet_mars.png")) ? 32 : 16;
		try {
			ctx.drawTexture(tex, x, y, size, size, 0f, 0f, dim, dim, dim, dim);
		} catch (Exception ignored) {
			ctx.fill(x, y, x + size, y + size, 0xFF556677);
		}
		planetHits.add(new PlanetHit(langKey, x, y, size));
	}

	private static void renderFlyingRocket(DrawContext ctx, int screenW, int screenH, float time) {
		int rocketY = Math.max(14, (int) (screenH * 0.14));
		float speed = 1.05f;
		float totalDist = screenW + 220.0f;
		float rocketX = -110.0f + ((time * speed) % totalDist);

		int rx = (int) rocketX;
		int ry = rocketY + (int) (MathHelper.sin(time * 0.08f) * 2.0f);

		float fireBaseX = rx + 12;
		float fireBaseY = ry + ROCKET_DRAW_H * 0.5f;

		Random fireRnd = new Random((tick / 2) * 13L);
		for (int i = 0; i < 20; i++) {
			float dist = fireRnd.nextFloat();
			float spread = (fireRnd.nextFloat() - 0.5f) * 2.0f;
			float fx = fireBaseX - (16 + dist * 48);
			float fy = fireBaseY + spread * (5 + dist * 9);
			int size = dist < 0.3f ? 4 : (dist < 0.65f ? 3 : 2);
			int r, g, b, a;
			if (dist < 0.3f) {
				r = 255; g = 230; b = 140; a = 210;
			} else if (dist < 0.6f) {
				r = 255; g = 145; b = 45; a = 155;
			} else {
				r = 180; g = 55; b = 30; a = 80;
			}
			ctx.fill((int) fx, (int) fy, (int) fx + size, (int) fy + size, (a << 24) | (r << 16) | (g << 8) | b);
		}

		try {
			ctx.drawTexture(ROCKET_TEXTURE, rx, ry, ROCKET_DRAW_W, ROCKET_DRAW_H,
					0f, 0f, ROCKET_TEX_W, ROCKET_TEX_H, ROCKET_TEX_W, ROCKET_TEX_H);
		} catch (Exception ignored) {}
	}

	private static void regenerateStars(int w, int h) {
		cachedW = w;
		cachedH = h;
		Random rnd = new Random(6789L);
		int count = 320;
		cachedStars = new int[count][6];
		for (int i = 0; i < count; i++) {
			int layer = 1 + rnd.nextInt(3);
			cachedStars[i] = new int[]{
					rnd.nextInt(Math.max(1, w)),
					rnd.nextInt(Math.max(1, h)),
					105 + rnd.nextInt(150),
					(layer == 3 && rnd.nextFloat() < 0.28f) ? 2 : 1,
					rnd.nextInt(4),
					layer
			};
		}
	}
}
