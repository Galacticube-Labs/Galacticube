#!/usr/bin/env python3
"""
Galacticube Modrinth storefront icon (512×512).

Cube faces: Earth GUI tile mapped 1:1 per texel (no UV squash / oval blobs).
Does NOT touch ``assets/modid/icon.png``.
"""
from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "modrinth-icon.png"
EARTH = ROOT / "src/main/resources/assets/galacticube/textures/gui/planet_earth.png"
SIZE = 512


def clamp(v: float, lo: int = 0, hi: int = 255) -> int:
	return max(lo, min(hi, int(round(v))))


def lerp(a: float, b: float, t: float) -> float:
	return a + (b - a) * t


def mix(c0, c1, t: float):
	return (
		clamp(lerp(c0[0], c1[0], t)),
		clamp(lerp(c0[1], c1[1], t)),
		clamp(lerp(c0[2], c1[2], t)),
	)


def put(px, x: int, y: int, rgb) -> None:
	if 0 <= x < SIZE and 0 <= y < SIZE:
		px[x, y] = (int(rgb[0]), int(rgb[1]), int(rgb[2]), 255)


def blend(px, x: int, y: int, rgba) -> None:
	if not (0 <= x < SIZE and 0 <= y < SIZE):
		return
	r, g, b, a = rgba
	if a >= 250:
		px[x, y] = (r, g, b, 255)
		return
	br, bg, bb, _ = px[x, y]
	t = a / 255.0
	px[x, y] = (
		clamp(br * (1 - t) + r * t),
		clamp(bg * (1 - t) + g * t),
		clamp(bb * (1 - t) + b * t),
		255,
	)


def soft_disc(px, cx: float, cy: float, r: float, color, alpha: int) -> None:
	ri = int(r) + 2
	for y in range(int(cy) - ri, int(cy) + ri + 1):
		for x in range(int(cx) - ri, int(cx) + ri + 1):
			d = math.hypot(x - cx, y - cy)
			if d > r:
				continue
			a = int(alpha * (1.0 - d / r) ** 1.8)
			if a > 0:
				blend(px, x, y, (color[0], color[1], color[2], a))


def iso(u: float, v: float, w: float, ox: float, oy: float, scale: float):
	x = ox + (u - w) * scale * 0.8660254
	y = oy + (u + w) * scale * 0.5 - v * scale
	return x, y


def fill_tri(px, a, b, c, color) -> None:
	"""Fill triangle ABC (screen space) with solid color — cover-tested."""
	ax, ay = a
	bx, by = b
	cx, cy = c
	min_x = max(0, int(math.floor(min(ax, bx, cx))))
	max_x = min(SIZE - 1, int(math.ceil(max(ax, bx, cx))))
	min_y = max(0, int(math.floor(min(ay, by, cy))))
	max_y = min(SIZE - 1, int(math.ceil(max(ay, by, cy))))
	area = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax)
	if abs(area) < 1e-6:
		return
	for y in range(min_y, max_y + 1):
		for x in range(min_x, max_x + 1):
			w0 = (bx - ax) * (y - ay) - (by - ay) * (x - ax)
			w1 = (cx - bx) * (y - by) - (cy - by) * (x - bx)
			w2 = (ax - cx) * (y - cy) - (ay - cy) * (x - cx)
			if area > 0:
				inside = w0 >= -0.5 and w1 >= -0.5 and w2 >= -0.5
			else:
				inside = w0 <= 0.5 and w1 <= 0.5 and w2 <= 0.5
			if inside:
				put(px, x, y, color)


def fill_quad(px, p0, p1, p2, p3, color) -> None:
	"""Quad as two triangles (p0-p1-p2, p0-p2-p3)."""
	fill_tri(px, p0, p1, p2, color)
	fill_tri(px, p0, p2, p3, color)


def shade_rgb(rgb, shade: float):
	return (clamp(rgb[0] * shade), clamp(rgb[1] * shade), clamp(rgb[2] * shade))


def _is_ice_or_cloud(rgb) -> bool:
	r, g, b = rgb
	# pale ice / fog from planet_earth.png (not green land)
	if g > r + 25 and g > 100:
		return False  # land / grass
	return b >= 150 and g >= 140 and r >= 130 and (b + g) > r * 1.6


def earth_face_grid(earth: Image.Image):
	"""
	Build a 16×16 color grid for cube faces.
	Strip ice/cloud rim → ocean so sides don't extrude a white 'V' frame.
	"""
	ew, eh = earth.size
	ep = earth.load()
	grid = [[ep[x, y][:3] for x in range(ew)] for y in range(eh)]
	ocean = (28, 78, 168)
	for y in range(eh):
		for x in range(ew):
			if _is_ice_or_cloud(grid[y][x]):
				grid[y][x] = ocean
	return grid


def draw_cube(px, earth: Image.Image, ox: float, oy: float, scale: float) -> None:
	"""
	Same Earth map on every face, 1 texel → 1 parallelogram (no stretch/extrude).
	Sides are shaded copies — readable continents, not vertical barcodes.
	"""
	grid = earth_face_grid(earth)
	eh = len(grid)
	ew = len(grid[0])

	def P(u, v, w):
		return iso(u, v, w, ox, oy, scale)

	# LEFT (w=1) — same upright map, slightly darker
	for j in range(eh):
		for i in range(ew):
			u0, u1 = i / ew, (i + 1) / ew
			v0, v1 = 1.0 - (j + 1) / eh, 1.0 - j / eh
			c = shade_rgb(grid[j][i], 0.88)
			fill_quad(px, P(u0, v0, 1.0), P(u1, v0, 1.0), P(u1, v1, 1.0), P(u0, v1, 1.0), c)

	# RIGHT (u=1) — same map, darker
	for j in range(eh):
		for i in range(ew):
			w0, w1 = i / ew, (i + 1) / ew
			v0, v1 = 1.0 - (j + 1) / eh, 1.0 - j / eh
			c = shade_rgb(grid[j][i], 0.72)
			fill_quad(px, P(1.0, v0, w0), P(1.0, v0, w1), P(1.0, v1, w1), P(1.0, v1, w0), c)

	# TOP — brightest upright map
	for j in range(eh):
		for i in range(ew):
			u0, u1 = i / ew, (i + 1) / ew
			w0, w1 = j / eh, (j + 1) / eh
			c = shade_rgb(grid[j][i], 1.05)
			fill_quad(px, P(u0, 1.0, w0), P(u1, 1.0, w0), P(u1, 1.0, w1), P(u0, 1.0, w1), c)

	# Thin crisp rim
	edge = (175, 232, 255)
	edge_d = (35, 80, 120)
	segs = [
		(P(0, 1, 0), P(1, 1, 0)),
		(P(1, 1, 0), P(1, 1, 1)),
		(P(1, 1, 1), P(0, 1, 1)),
		(P(0, 1, 1), P(0, 1, 0)),
		(P(1, 1, 0), P(1, 0, 0)),
		(P(1, 1, 1), P(1, 0, 1)),
		(P(0, 1, 1), P(0, 0, 1)),
		(P(1, 0, 0), P(1, 0, 1)),
		(P(1, 0, 1), P(0, 0, 1)),
	]
	for (x0, y0), (x1, y1) in segs:
		steps = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
		for s in range(steps + 1):
			t = s / max(1, steps)
			xi = int(round(x0 + (x1 - x0) * t))
			yi = int(round(y0 + (y1 - y0) * t))
			for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
				blend(px, xi + dx, yi + dy, (*edge_d, 120))
			put(px, xi, yi, edge)


def draw_rocket(px, cx: float, cy: float, s: float = 1.0) -> None:
	angle = -0.42
	ca, sa = math.cos(angle), math.sin(angle)

	def xf(lx, ly):
		return cx + (lx * ca - ly * sa) * s, cy + (lx * sa + ly * ca) * s

	def fill_rect(x0, y0, x1, y1, c):
		for ly in range(y0, y1 + 1):
			for lx in range(x0, x1 + 1):
				x, y = xf(lx, ly)
				put(px, int(round(x)), int(round(y)), c)

	body = (236, 240, 245)
	shade = (200, 205, 215)
	fin = (196, 48, 48)
	fin_d = (140, 30, 30)
	window = (70, 160, 210)
	nose = (250, 252, 255)

	fill_rect(-6, -26, 6, 16, body)
	fill_rect(3, -26, 6, 16, shade)
	for ly in range(-34, -26):
		hw = 1 + (ly + 34) // 2
		fill_rect(-hw, ly, hw, ly, nose)
	fill_rect(-4, -9, 4, -1, (40, 70, 100))
	fill_rect(-3, -8, 3, -2, window)
	fill_rect(-2, -7, 2, -3, (150, 215, 245))
	fill_rect(-2, -7, -1, -6, (220, 240, 255))
	fill_rect(-14, 8, -7, 18, fin)
	fill_rect(-14, 16, -7, 18, fin_d)
	fill_rect(7, 8, 14, 18, fin)
	fill_rect(7, 16, 14, 18, fin_d)
	for i in range(22):
		ly = 18 + i
		hw = 2 + i // 4
		t = i / 22
		c = mix((255, 230, 90), (255, 70, 20), t)
		a = int(220 * (1 - t))
		for lx in range(-hw, hw + 1):
			x, y = xf(lx, ly)
			blend(px, int(round(x)), int(round(y)), (*c, a))


def main() -> None:
	assert EARTH.is_file(), f"missing {EARTH}"
	earth = Image.open(EARTH).convert("RGBA")
	rnd = random.Random(7)

	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()

	for y in range(SIZE):
		for x in range(SIZE):
			tx = x / (SIZE - 1)
			ty = y / (SIZE - 1)
			base = mix((5, 7, 16), (12, 18, 40), 1.0 - ty * 0.85)
			n1 = math.exp(-(((tx - 0.78) ** 2) / 0.07 + ((ty - 0.22) ** 2) / 0.05))
			n2 = math.exp(-(((tx - 0.18) ** 2) / 0.09 + ((ty - 0.75) ** 2) / 0.08))
			c = mix(base, (36, 64, 120), n1 * 0.45)
			c = mix(c, (55, 30, 90), n2 * 0.28)
			px[x, y] = (*c, 255)

	for _ in range(650):
		x = rnd.randint(0, SIZE - 1)
		y = rnd.randint(0, SIZE - 1)
		br = rnd.randint(160, 255)
		put(px, x, y, (br, br, br))
		if rnd.random() < 0.035:
			for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
				blend(px, x + dx, y + dy, (br, br, br, 90))

	soft_disc(px, 256, 285, 195, (60, 140, 210), 55)
	soft_disc(px, 256, 265, 110, (100, 190, 240), 35)

	draw_cube(px, earth, ox=256, oy=305, scale=175)
	draw_rocket(px, cx=148, cy=142, s=1.45)

	for y in range(SIZE):
		for x in range(SIZE):
			dx = (x - SIZE / 2) / (SIZE / 2)
			dy = (y - SIZE / 2) / (SIZE / 2)
			v = max(0.0, (dx * dx + dy * dy) - 0.62) / 0.85
			if v > 0:
				r, g, b, a = px[x, y]
				f = 1.0 - min(1.0, v) * 0.38
				px[x, y] = (clamp(r * f), clamp(g * f), clamp(b * f), 255)

	img.save(OUT, "PNG", optimize=True)
	print("Wrote", OUT, img.size)
	print("Earth texels mapped 1:1 per face — no UV offset")
	print("Did NOT touch assets/modid/icon.png")


if __name__ == "__main__":
	main()
