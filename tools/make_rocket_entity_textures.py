#!/usr/bin/env python3
"""
Fully original 128×128 rocket skins for GalacticubeRocketModel.
No third-party texture files are read.

Important: the atlas is filled opaque first. Zero-thickness model faces + cutout
rendering turn transparent UV samples into literal holes (floating boosters).
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/galacticube/textures/entity/rocket"
ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
SIZE = 128


def clamp(v: float) -> int:
	return int(max(0, min(255, round(v))))


def mix(a, b, t: float):
	t = max(0.0, min(1.0, t))
	return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def shade(c, f: float):
	return tuple(clamp(v * f) for v in c)


TIERS = {
	1: dict(
		out="tier_1_rocket.png", item="lunar_rocket.png",
		hull=(210, 214, 222), mid=(168, 174, 184), dark=(72, 76, 86),
		metal=(40, 42, 50), deep=(28, 30, 36),
		accent=(228, 82, 46), accent2=(255, 178, 82),
		window=(42, 172, 208), glass=(170, 235, 250),
		glow=(255, 152, 48), seam=(96, 100, 112),
	),
	2: dict(
		out="tier_2_rocket.png", item="lunar_rocket_level_2.png",
		hull=(200, 208, 220), mid=(150, 162, 180), dark=(58, 68, 86),
		metal=(36, 44, 56), deep=(24, 30, 40),
		accent=(38, 118, 210), accent2=(118, 198, 252),
		window=(55, 195, 250), glass=(190, 240, 255),
		glow=(255, 150, 50), seam=(84, 96, 116),
	),
	3: dict(
		out="tier_3_rocket.png", item="lunar_rocket_level_3.png",
		hull=(202, 188, 172), mid=(156, 138, 120), dark=(74, 60, 50),
		metal=(42, 36, 34), deep=(28, 24, 22),
		accent=(218, 96, 36), accent2=(248, 168, 70),
		window=(255, 168, 70), glass=(255, 228, 170),
		glow=(255, 120, 36), seam=(102, 86, 74),
	),
	4: dict(
		out="tier_4_rocket.png", item="lunar_rocket_level_4.png",
		hull=(188, 184, 204), mid=(140, 132, 164), dark=(58, 48, 76),
		metal=(36, 30, 48), deep=(22, 18, 32),
		accent=(148, 72, 210), accent2=(210, 130, 255),
		window=(160, 120, 255), glass=(228, 205, 255),
		glow=(255, 110, 190), seam=(90, 74, 112),
	),
}


class Atlas:
	def __init__(self, cfg):
		# Opaque fill — never leave transparent UV holes for cutout rendering.
		base = (*cfg["deep"], 255)
		self.im = Image.new("RGBA", (SIZE, SIZE), base)
		self.px = self.im.load()
		self.cfg = cfg
		# soft plate noise so empty UV still looks metallic
		for y in range(SIZE):
			for x in range(SIZE):
				t = 0.92 + 0.08 * (((x * 3 + y * 7) % 5) / 4.0)
				self.put(x, y, shade(cfg["metal"], t))

	def put(self, x, y, c):
		x &= SIZE - 1
		y &= SIZE - 1
		self.px[x, y] = (*c[:3], 255)

	def rect(self, x0, y0, w, h, c):
		for y in range(y0, y0 + h):
			for x in range(x0, x0 + w):
				self.put(x, y, c)

	def hull_sheet(self, x0, y0, w, h, cfg, accent_y=None, win=None):
		H, M, D, S = cfg["hull"], cfg["mid"], cfg["dark"], cfg["seam"]
		for y in range(h):
			for x in range(w):
				u = x / max(1, w - 1)
				cyl = 0.72 + 0.38 * (1.0 - abs(u - 0.5) * 2.0) ** 1.2
				corr = 1.0 + 0.06 * (((y // 2) % 2) * 2 - 1)
				cell = 8
				gx, gy = x % cell, y % cell
				plate = 0.86 if gx == 0 or gy == 0 else 1.0
				col = mix(D, H, cyl * 0.55 + 0.35)
				col = mix(col, M, 0.25)
				col = shade(col, corr * plate)
				if gx == 2 and gy == 2:
					col = shade(H, 1.28)
				elif gx == 6 and gy == 6:
					col = shade(S, 0.9)
				col = shade(col, 1.06 - y * 0.0015)
				if x == 0 or y == 0:
					col = shade(col, 1.16)
				if x == w - 1 or y == h - 1:
					col = shade(col, 0.74)
				self.put(x0 + x, y0 + y, col)

		if accent_y is not None:
			ay, ah = accent_y
			for y in range(ay, ay + ah):
				for x in range(w):
					u = x / max(1, w - 1)
					cyl = 0.75 + 0.3 * (1.0 - abs(u - 0.5) * 2)
					c = mix(cfg["accent"], cfg["accent2"], u)
					self.put(x0 + x, y0 + y, shade(c, cyl))

		if win is not None:
			wx, wy, ww, wh = win
			self.window(x0 + wx, y0 + wy, ww, wh, cfg)

	def window(self, x0, y0, w, h, cfg):
		self.rect(x0, y0, w, h, cfg["dark"])
		for y in range(1, h - 1):
			for x in range(1, w - 1):
				t = 0.55 + 0.45 * (1.0 - (x + y) / (w + h))
				self.put(x0 + x, y0 + y, mix(cfg["window"], cfg["glass"], t))
		for i in range(min(w - 2, h - 2, 4)):
			self.put(x0 + 2 + i, y0 + 2 + i, cfg["glass"])

	def metal_block(self, x0, y0, w, h, cfg, warm=False):
		for y in range(h):
			for x in range(w):
				t = 1.1 - (x + y) / max(1, w + h)
				base = mix(cfg["metal"], cfg["mid"], 0.35) if not warm else mix(cfg["accent"], cfg["metal"], 0.35)
				col = shade(base, t)
				if x % 4 == 0 or y % 4 == 0:
					col = shade(col, 0.85)
				if x == 0 or y == 0:
					col = shade(col, 1.2)
				if x == w - 1 or y == h - 1:
					col = shade(col, 0.7)
				self.put(x0 + x, y0 + y, col)

	def accent_block(self, x0, y0, w, h, cfg):
		for y in range(h):
			for x in range(w):
				u = x / max(1, w - 1)
				v = y / max(1, h - 1)
				c = mix(cfg["accent"], cfg["accent2"], u * 0.6 + v * 0.2)
				c = shade(c, 1.08 - v * 0.2 - abs(u - 0.5) * 0.15)
				if x % 5 == 0:
					c = shade(c, 0.82)
				if x == 0 or y == 0:
					c = shade(c, 1.15)
				self.put(x0 + x, y0 + y, c)

	def glow(self, cx, cy, r, cfg):
		for y in range(cy - r - 1, cy + r + 2):
			for x in range(cx - r - 1, cx + r + 2):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d <= r + 0.2:
					t = max(0.0, 1.0 - d / (r + 0.01))
					c = mix(cfg["accent"], cfg["glow"], t ** 0.65)
					c = mix(c, (255, 240, 180), t ** 3 * 0.5)
					self.put(x, y, c)

	def fin(self, x0, y0, w, h, cfg):
		for y in range(h):
			span = max(2, int(w * (0.35 + 0.65 * (1.0 - y / max(1, h - 1)))))
			for x in range(span):
				u = x / max(1, span - 1)
				v = y / max(1, h - 1)
				c = mix(cfg["accent"], cfg["accent2"], v)
				c = shade(c, 1.1 - v * 0.25 - u * 0.1)
				if x == 0:
					c = shade(c, 1.2)
				if x == span - 1 or y == h - 1:
					c = shade(c, 0.75)
				if x <= 1:
					c = mix(c, cfg["accent2"], 0.35)
				self.put(x0 + x, y0 + y, c)

	def cone(self, x0, y0, cfg):
		widths = [16, 14, 12, 10, 8, 6, 4]
		y = y0
		for i, ww in enumerate(widths):
			ox = x0 + (16 - ww) // 2
			for yy in range(3):
				for x in range(ww):
					u = x / max(1, ww - 1)
					cyl = 0.7 + 0.35 * (1.0 - abs(u - 0.5) * 2)
					c = mix(cfg["mid"], cfg["hull"], 1.0 - i / 8)
					if i == 0 and yy < 2:
						c = cfg["accent"]
					self.put(ox + x, y + yy, shade(c, cyl))
			y += 3
		self.metal_block(x0 + 6, y, 4, 4, cfg)
		self.accent_block(x0 + 5, y + 4, 6, 3, cfg)

	def booster_tube(self, x0, y0, w, h, cfg):
		"""Tall side-booster body (e.g. UV 96,28 size 8x35)."""
		for y in range(h):
			for x in range(w):
				u = x / max(1, w - 1)
				cyl = 0.65 + 0.4 * (1.0 - abs(u - 0.5) * 2) ** 1.1
				col = mix(cfg["deep"], cfg["mid"], cyl)
				if y % 6 == 0:
					col = mix(col, cfg["accent"], 0.35)
				if x == 0 or x == w - 1:
					col = shade(col, 0.7)
				self.put(x0 + x, y0 + y, col)
		# nozzle glow near bottom
		self.glow(x0 + w // 2, y0 + h - 4, max(2, w // 3), cfg)
		self.accent_block(x0 + 1, y0, w - 2, 3, cfg)

	def strut_panel(self, x0, y0, w, h, cfg):
		"""Connector brace between body and boosters (UV ~82,85)."""
		self.metal_block(x0, y0, w, h, cfg)
		for y in range(2, h - 2, 3):
			self.rect(x0 + 2, y0 + y, w - 4, 1, cfg["accent"])
		self.rect(x0 + w // 2 - 1, y0 + 2, 2, h - 4, shade(cfg["accent2"], 0.85))


def paint(cfg: dict) -> Image.Image:
	a = Atlas(cfg)

	# Body faces (front / side)
	a.hull_sheet(0, 0, 36, 59, cfg, accent_y=(22, 3), win=(12, 10, 10, 9))
	a.hull_sheet(36, 0, 36, 59, cfg, accent_y=(22, 3), win=(12, 10, 10, 9))
	a.hull_sheet(72, 0, 8, 59, cfg)
	a.hull_sheet(0, 59, 36, 20, cfg, accent_y=(6, 2))

	# Rings / vents
	a.metal_block(0, 48, 22, 4, cfg)
	a.rect(0, 49, 22, 1, cfg["accent"])
	a.metal_block(0, 62, 22, 7, cfg)
	for x in range(2, 20, 3):
		a.rect(x, 64, 2, 3, cfg["deep"])
	a.metal_block(8, 44, 18, 2, cfg)

	# Corner posts / beams
	a.metal_block(0, 77, 8, 44, cfg)
	a.rect(0, 88, 8, 2, cfg["accent"])
	a.metal_block(72, 64, 8, 48, cfg)

	# Side boosters (tier 3/4) — critical opaque islands
	a.booster_tube(96, 28, 8, 36, cfg)
	a.booster_tube(104, 16, 8, 12, cfg)
	a.metal_block(16, 115, 16, 8, cfg)
	a.glow(20, 119, 3, cfg)
	a.metal_block(72, 28, 12, 8, cfg)

	# Struts / braces (were transparent → floating boosters)
	a.strut_panel(82, 85, 24, 16, cfg)
	a.metal_block(102, 120, 20, 8, cfg)
	a.accent_block(102, 124, 16, 4, cfg)

	# Tanks / pods
	a.accent_block(88, 0, 14, 15, cfg)
	a.accent_block(102, 0, 14, 15, cfg)
	a.rect(88, 6, 14, 2, cfg["dark"])
	a.rect(102, 6, 14, 2, cfg["dark"])
	a.glow(95, 11, 2, cfg)
	a.glow(109, 11, 2, cfg)
	a.accent_block(40, 101, 20, 18, cfg)
	a.glow(50, 110, 4, cfg)

	# Nose / tip
	a.cone(65, 45, cfg)
	a.metal_block(104, 67, 10, 12, cfg)
	a.metal_block(88, 69, 8, 4, cfg)
	a.metal_block(80, 69, 8, 20, cfg)
	a.accent_block(64, 69, 8, 8, cfg)
	a.metal_block(120, 0, 8, 48, cfg)
	a.rect(120, 36, 4, 4, cfg["accent2"])
	a.metal_block(80, 0, 8, 16, cfg)
	a.metal_block(80, 16, 16, 12, cfg)

	# Fins
	a.accent_block(72, 0, 12, 20, cfg)
	a.fin(72, 21, 12, 20, cfg)
	a.accent_block(84, 21, 12, 20, cfg)

	# Engine bells
	a.metal_block(94, 15, 20, 20, cfg)
	a.metal_block(78, 22, 16, 16, cfg)
	a.glow(104, 27, 6, cfg)
	a.glow(86, 30, 5, cfg)
	a.rect(96, 18, 14, 2, cfg["accent"])
	a.metal_block(0, 91, 20, 24, cfg)
	a.metal_block(0, 114, 20, 12, cfg)
	a.glow(8, 120, 4, cfg)

	# Extra hull for tall T4 body / pyramid planes
	a.hull_sheet(27, 77, 20, 24, cfg, accent_y=(8, 2))
	a.hull_sheet(27, 89, 20, 14, cfg)
	a.metal_block(73, 29, 12, 20, cfg)
	a.hull_sheet(88, 80, 20, 40, cfg, accent_y=(12, 2))
	a.metal_block(104, 26, 12, 28, cfg)
	a.glow(110, 40, 5, cfg)
	a.accent_block(112, 18, 8, 8, cfg)
	a.accent_block(0, 120, 8, 8, cfg)
	a.metal_block(0, 71, 10, 6, cfg)
	a.rect(0, 72, 10, 1, cfg["accent"])

	# Floor / ceiling planes that use negative UV wrap — keep dense metal strip at edges
	a.metal_block(110, 110, 18, 18, cfg)
	a.hull_sheet(100, 100, 28, 20, cfg)

	return a.im


def item_icon(cfg: dict, path: Path):
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(im)
	h, a, m, g, w = cfg["hull"], cfg["accent"], cfg["metal"], cfg["glow"], cfg["window"]
	d.polygon([(8, 0), (10, 3), (6, 3)], fill=a)
	d.rectangle([6, 3, 9, 5], fill=shade(h, 0.95))
	d.rectangle([5, 5, 10, 11], fill=h)
	d.rectangle([5, 7, 10, 8], fill=a)
	d.rectangle([6, 5, 9, 6], fill=w)
	d.polygon([(5, 9), (2, 14), (5, 12)], fill=a)
	d.polygon([(10, 9), (13, 14), (10, 12)], fill=a)
	d.rectangle([6, 11, 9, 13], fill=m)
	d.point((7, 14), fill=g)
	d.point((8, 14), fill=g)
	d.point((8, 15), fill=shade(g, 1.1))
	im.save(path)


def main():
	OUT.mkdir(parents=True, exist_ok=True)
	ITEM.mkdir(parents=True, exist_ok=True)
	for cfg in TIERS.values():
		paint(cfg).save(OUT / cfg["out"])
		item_icon(cfg, ITEM / cfg["item"])
		print(cfg["out"])
	print("opaque atlases ready")


if __name__ == "__main__":
	main()
