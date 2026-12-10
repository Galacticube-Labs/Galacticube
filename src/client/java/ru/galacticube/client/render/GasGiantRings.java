package ru.galacticube.client.render;

import net.minecraft.client.gui.DrawContext;

/**
 * Distinct ring systems for the four Sol gas giants (map icons + detail screens).
 * Restored from galacticube-fabric-2.0.5 (ellipse pixel bands).
 */
public final class GasGiantRings {
	private GasGiantRings() {}

	public static boolean hasRings(String bodyId) {
		if (bodyId == null) return false;
		String id = shortId(bodyId);
		return id.equals("jupiter") || id.equals("saturn")
				|| id.equals("uranus") || id.equals("neptune");
	}

	/** Back half of rings (draw before the planet body). */
	public static void drawBehind(DrawContext ctx, String bodyId, int cx, int cy, int bodySize) {
		draw(ctx, bodyId, cx, cy, bodySize, true);
	}

	/** Front half of rings (draw after the planet body). */
	public static void drawFront(DrawContext ctx, String bodyId, int cx, int cy, int bodySize) {
		draw(ctx, bodyId, cx, cy, bodySize, false);
	}

	public static void drawAll(DrawContext ctx, String bodyId, int cx, int cy, int bodySize) {
		drawBehind(ctx, bodyId, cx, cy, bodySize);
		drawFront(ctx, bodyId, cx, cy, bodySize);
	}

	private static void draw(DrawContext ctx, String bodyId, int cx, int cy, int bodySize, boolean behind) {
		String id = shortId(bodyId);
		int half = Math.max(4, bodySize / 2);
		switch (id) {
			case "jupiter" -> drawJupiter(ctx, cx, cy, half, behind);
			case "saturn" -> drawSaturn(ctx, cx, cy, half, behind);
			case "uranus" -> drawUranus(ctx, cx, cy, half, behind);
			case "neptune" -> drawNeptune(ctx, cx, cy, half, behind);
			default -> {}
		}
	}

	/** Faint dusty disc — thin, warm gray, close-in. */
	private static void drawJupiter(DrawContext ctx, int cx, int cy, int half, boolean behind) {
		int rx = Math.max(half + 2, (int) (half * 1.35f));
		int ry = Math.max(2, (int) (half * 0.22f));
		int color = 0x66B8A090;
		drawEllipseBand(ctx, cx, cy, rx, ry, 0, 1, color, behind, Axis.HORIZONTAL, false);
	}

	/** Classic wide multi-band system with a Cassini gap. */
	private static void drawSaturn(DrawContext ctx, int cx, int cy, int half, boolean behind) {
		int rxOuter = Math.max(half + 6, (int) (half * 2.05f));
		int ryOuter = Math.max(3, (int) (half * 0.42f));
		int rxInner = Math.max(half + 2, (int) (half * 1.25f));
		int ryInner = Math.max(2, (int) (half * 0.28f));
		drawEllipseBand(ctx, cx, cy, rxOuter, ryOuter, 0, 2, 0xEED8C8A0, behind, Axis.HORIZONTAL, false);
		drawEllipseBand(ctx, cx, cy, (rxOuter + rxInner) / 2, (ryOuter + ryInner) / 2, 0, 1, 0x55A08060, behind, Axis.HORIZONTAL, false);
		drawEllipseBand(ctx, cx, cy, rxInner, ryInner, 0, 2, 0xFFF0E0B8, behind, Axis.HORIZONTAL, false);
	}

	/** Near-vertical thin ice rings (Uranus tilt). */
	private static void drawUranus(DrawContext ctx, int cx, int cy, int half, boolean behind) {
		int rx = Math.max(2, (int) (half * 0.28f));
		int ry = Math.max(half + 3, (int) (half * 1.55f));
		drawEllipseBand(ctx, cx, cy, rx, ry, 0, 1, 0xAAD0F0F8, behind, Axis.VERTICAL, false);
		drawEllipseBand(ctx, cx, cy, Math.max(1, rx - 1), Math.max(half + 1, ry - 2), 0, 1, 0x8890D8E8, behind, Axis.VERTICAL, false);
	}

	/** Thin incomplete arcs (Neptune-style). */
	private static void drawNeptune(DrawContext ctx, int cx, int cy, int half, boolean behind) {
		int rx = Math.max(half + 3, (int) (half * 1.55f));
		int ry = Math.max(2, (int) (half * 0.30f));
		drawEllipseBand(ctx, cx, cy, rx, ry, 0, 1, 0xAA90B8E0, behind, Axis.HORIZONTAL, true);
	}

	private enum Axis { HORIZONTAL, VERTICAL }

	private static void drawEllipseBand(DrawContext ctx, int cx, int cy, int rx, int ry,
										int thickness, int stepDeg, int color, boolean behind,
										Axis axis, boolean arcsOnly) {
		if (rx <= 0 || ry <= 0) return;
		int step = Math.max(1, stepDeg);
		for (int t = 0; t <= thickness; t++) {
			int trx = rx - t;
			int try_ = Math.max(1, ry - t / 2);
			for (int a = 0; a < 360; a += step) {
				if (arcsOnly) {
					// Adams-like arcs: two bright segments, gaps elsewhere
					int m = a % 180;
					if (m > 55 && m < 125) continue;
				}
				double rad = Math.toRadians(a);
				int px = cx + (int) Math.round(Math.cos(rad) * trx);
				int py = cy + (int) Math.round(Math.sin(rad) * try_);
				boolean isBehind = axis == Axis.HORIZONTAL ? (py < cy) : (px < cx);
				if (isBehind != behind) continue;
				ctx.fill(px, py, px + 1, py + 1, color);
			}
		}
	}

	private static String shortId(String id) {
		int i = id.indexOf(':');
		return i >= 0 ? id.substring(i + 1) : id;
	}
}
