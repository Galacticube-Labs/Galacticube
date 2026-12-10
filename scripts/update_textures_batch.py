"""Generate updated Galacticube item/block textures + advancement tab background."""
from __future__ import annotations

import os
import random
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(r"d:\Galacticube")
TEX = ROOT / "src/main/resources/assets/galacticube/textures"
VANILLA = ROOT / ".tmp_vanilla"
OUT_BG = TEX / "gui/advancements/backgrounds"


def save(im: Image.Image, rel: str) -> None:
	path = TEX / rel
	path.parent.mkdir(parents=True, exist_ok=True)
	im.save(path)
	print("wrote", rel, im.size)


def new16() -> Image.Image:
	return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def put(im: Image.Image, x: int, y: int, rgba: tuple[int, int, int, int]) -> None:
	if 0 <= x < im.width and 0 <= y < im.height:
		im.putpixel((x, y), rgba)


def recolor_keep_alpha(src: Image.Image, map_fn) -> Image.Image:
	im = src.convert("RGBA")
	px = im.load()
	for y in range(im.height):
		for x in range(im.width):
			r, g, b, a = px[x, y]
			if a == 0:
				continue
			px[x, y] = map_fn(r, g, b, a)
	return im


def is_blueish(r: int, g: int, b: int) -> bool:
	return b > r + 15 and b > g + 5 and b > 60


def iron_to_ancient(r: int, g: int, b: int, a: int):
	# cool bronze / aged gold-steel
	v = (r + g + b) / 3.0 / 255.0
	nr = int(min(255, 40 + v * 170 + 35))
	ng = int(min(255, 28 + v * 120 + 18))
	nb = int(min(255, 18 + v * 70 + 8))
	return (nr, ng, nb, a)


def water_to_methane(r: int, g: int, b: int, a: int):
	if is_blueish(r, g, b):
		# map blue water tones to yellow methane
		v = b / 255.0
		nr = int(min(255, 180 + v * 70))
		ng = int(min(255, 150 + v * 80))
		nb = int(max(0, 20 + (1 - v) * 40))
		return (nr, ng, nb, a)
	return (r, g, b, a)


def make_noise_block(base: tuple[int, int, int], amp: int = 18, seed: int = 1) -> Image.Image:
	rng = random.Random(seed)
	im = new16()
	for y in range(16):
		for x in range(16):
			d = rng.randint(-amp, amp)
			c = tuple(max(0, min(255, ch + d)) for ch in base) + (255,)
			put(im, x, y, c)
	return im


def crystal_shard(colors: list[tuple[int, int, int]], seed: int = 0) -> Image.Image:
	"""Vertical jagged crystal item."""
	rng = random.Random(seed)
	im = new16()
	# silhouette mask roughly diamond
	pts = [
		(7, 1), (9, 1), (11, 4), (12, 7), (11, 10), (9, 13), (7, 14), (5, 13),
		(3, 10), (2, 7), (3, 4), (5, 1),
	]
	# fill scanline
	for y in range(16):
		xs = []
		for i in range(len(pts)):
			x0, y0 = pts[i]
			x1, y1 = pts[(i + 1) % len(pts)]
			if (y0 <= y < y1) or (y1 <= y < y0):
				t = (y - y0) / (y1 - y0) if y1 != y0 else 0
				xs.append(x0 + t * (x1 - x0))
		if len(xs) >= 2:
			lo, hi = int(min(xs)), int(max(xs))
			for x in range(lo, hi + 1):
				t = (y - 1) / 13.0
				edge = min(x - lo, hi - x)
				idx = 0 if edge <= 0 else (1 if edge == 1 else 2)
				c = colors[min(idx, len(colors) - 1)]
				# highlight
				if edge >= 2 and y < 6:
					c = colors[0]
				shade = rng.randint(-8, 8)
				put(im, x, y, tuple(max(0, min(255, ch + shade)) for ch in c) + (255,))
	return im


def powder_pile(colors: list[tuple[int, int, int]], seed: int = 0) -> Image.Image:
	rng = random.Random(seed)
	im = new16()
	for y in range(6, 15):
		w = 3 + (y - 6) // 2
		cx = 8
		for x in range(cx - w, cx + w + 1):
			if 1 <= x <= 14:
				c = colors[rng.randrange(len(colors))]
				put(im, x, y, c + (255,))
	# sparkles
	for _ in range(6):
		x, y = rng.randint(3, 12), rng.randint(5, 12)
		put(im, x, y, colors[0] + (255,))
	return im


def fiber_bundle() -> Image.Image:
	im = new16()
	# rusty martian fiber strands
	palette = [
		(180, 90, 55), (210, 120, 70), (140, 70, 45), (230, 160, 100), (120, 55, 35),
	]
	paths = [
		[(3, 2), (4, 5), (5, 8), (6, 11), (7, 14)],
		[(6, 1), (7, 4), (8, 7), (9, 10), (10, 13)],
		[(9, 2), (10, 5), (11, 8), (12, 11), (13, 14)],
		[(5, 3), (6, 6), (7, 9), (8, 12)],
	]
	for i, path in enumerate(paths):
		c = palette[i % len(palette)]
		for x, y in path:
			put(im, x, y, c + (255,))
			put(im, x + 1, y, palette[(i + 1) % len(palette)] + (255,))
			if y + 1 < 16:
				put(im, x, y + 1, palette[(i + 2) % len(palette)] + (220,))
	return im


def worker_console() -> Image.Image:
	im = new16()
	# metal frame
	for y in range(16):
		for x in range(16):
			base = 48 + ((x + y) % 3) * 6
			put(im, x, y, (base, base + 4, base + 10, 255))
	# bezel
	for x in range(2, 14):
		for y in range(2, 10):
			put(im, x, y, (22, 28, 36, 255))
	# screen cyan
	for x in range(3, 13):
		for y in range(3, 9):
			v = 90 + (x + y) % 5 * 12
			put(im, x, y, (40, min(255, v + 80), min(255, v + 120), 255))
	# scanlines
	for x in range(3, 13):
		put(im, x, 5, (20, 180, 220, 255))
		put(im, x, 7, (30, 140, 190, 255))
	# buttons
	btns = [(4, 11, (220, 70, 60)), (7, 11, (80, 220, 120)), (10, 11, (70, 120, 230))]
	for x, y, c in btns:
		put(im, x, y, c + (255,))
		put(im, x + 1, y, c + (255,))
		put(im, x, y + 1, tuple(max(0, ch - 40) for ch in c) + (255,))
		put(im, x + 1, y + 1, tuple(max(0, ch - 40) for ch in c) + (255,))
	return im


def energy_matrix() -> Image.Image:
	im = new16()
	# outer frame
	for i in range(16):
		put(im, i, 0, (30, 40, 70, 255))
		put(im, i, 15, (30, 40, 70, 255))
		put(im, 0, i, (30, 40, 70, 255))
		put(im, 15, i, (30, 40, 70, 255))
	for y in range(1, 15):
		for x in range(1, 15):
			put(im, x, y, (18, 22, 40, 255))
	# circuit ring
	for y in range(3, 13):
		for x in range(3, 13):
			if x in (3, 12) or y in (3, 12) or (x + y) % 5 == 0:
				put(im, x, y, (60, 160, 255, 255))
	# core
	for y in range(6, 10):
		for x in range(6, 10):
			put(im, x, y, (140, 220, 255, 255))
	put(im, 7, 7, (255, 255, 255, 255))
	put(im, 8, 8, (200, 240, 255, 255))
	return im


def miranda_note() -> Image.Image:
	im = new16()
	# paper
	for y in range(2, 14):
		for x in range(3, 13):
			shade = 220 - (x + y) % 4 * 4
			put(im, x, y, (shade, shade - 8, shade - 30, 255))
	# folded corner
	put(im, 11, 2, (180, 170, 140, 255))
	put(im, 12, 3, (0, 0, 0, 0))
	# text lines (dark purple miranda ink)
	for y in (5, 7, 9, 11):
		for x in range(5, 11):
			put(im, x, y, (70, 40, 90, 255))
	# red stamp
	put(im, 9, 12, (180, 40, 50, 255))
	put(im, 10, 12, (180, 40, 50, 255))
	return im


def lunar_stick() -> Image.Image:
	im = new16()
	# pale lunar wood / metal rod diagonal
	cols = [(210, 215, 230), (170, 180, 200), (120, 130, 150), (90, 100, 120)]
	coords = [(2, 13), (3, 12), (4, 11), (5, 10), (6, 9), (7, 8), (8, 7), (9, 6), (10, 5), (11, 4), (12, 3), (13, 2)]
	for i, (x, y) in enumerate(coords):
		c = cols[i % len(cols)]
		put(im, x, y, c + (255,))
		put(im, x + 1, y, cols[(i + 1) % len(cols)] + (255,))
		put(im, x, y - 1, cols[0] + (255,))
	# crystal tip
	put(im, 13, 1, (180, 220, 255, 255))
	put(im, 14, 1, (220, 240, 255, 255))
	put(im, 13, 2, (140, 190, 230, 255))
	return im


def lunar_boss_head_item() -> Image.Image:
	im = new16()
	# helmeted head front
	for y in range(2, 14):
		for x in range(3, 13):
			v = 40 + (x + y) % 3 * 8
			put(im, x, y, (v, v + 5, v + 25, 255))
	# visor
	for x in range(4, 12):
		for y in range(5, 9):
			put(im, x, y, (10, 14, 28, 255))
	# glowing eyes
	for x, y in [(5, 6), (6, 6), (9, 6), (10, 6)]:
		put(im, x, y, (80, 220, 255, 255))
	put(im, 5, 7, (40, 160, 220, 255))
	put(im, 6, 7, (40, 160, 220, 255))
	put(im, 9, 7, (40, 160, 220, 255))
	put(im, 10, 7, (40, 160, 220, 255))
	# crest
	for x in range(5, 11):
		put(im, x, 2, (160, 170, 210, 255))
		put(im, x, 3, (100, 110, 160, 255))
	return im


def make_player_skin_lunar_boss() -> Image.Image:
	"""64x64 classic Steve UV layout, lunar armored boss."""
	im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	armor = (55, 60, 90, 255)
	armor_d = (35, 40, 65, 255)
	armor_h = (90, 100, 140, 255)
	glow = (80, 220, 255, 255)
	glow_d = (40, 140, 200, 255)
	plate = (120, 125, 150, 255)

	def fill_rect(x0, y0, w, h, c):
		for y in range(y0, y0 + h):
			for x in range(x0, x0 + w):
				put(im, x, y, c)

	def shade_rect(x0, y0, w, h, c0, c1):
		for y in range(y0, y0 + h):
			for x in range(x0, x0 + w):
				t = ((x - x0) + (y - y0)) / max(1, w + h)
				c = tuple(int(c0[i] * (1 - t) + c1[i] * t) for i in range(3)) + (255,)
				put(im, x, y, c)

	# Head (8x8 faces) — Steve layout
	# top
	fill_rect(8, 0, 8, 8, armor_h)
	# bottom
	fill_rect(16, 0, 8, 8, armor_d)
	# right / front / left / back
	fill_rect(0, 8, 8, 8, armor)
	shade_rect(8, 8, 8, 8, armor_h, armor)  # front
	fill_rect(16, 8, 8, 8, armor)
	fill_rect(24, 8, 8, 8, armor_d)
	# eyes on front
	put(im, 10, 12, glow)
	put(im, 11, 12, glow)
	put(im, 13, 12, glow)
	put(im, 14, 12, glow)
	put(im, 10, 13, glow_d)
	put(im, 11, 13, glow_d)
	put(im, 13, 13, glow_d)
	put(im, 14, 13, glow_d)
	# mouth grill
	for x in range(10, 15):
		put(im, x, 14, (20, 24, 40, 255))

	# Body
	fill_rect(20, 16, 8, 4, plate)  # top
	fill_rect(28, 16, 8, 4, armor_d)  # bottom
	fill_rect(16, 20, 4, 12, armor)  # right
	shade_rect(20, 20, 8, 12, plate, armor)  # front
	fill_rect(28, 20, 4, 12, armor)  # left
	fill_rect(32, 20, 8, 12, armor_d)  # back
	# chest glow
	for x in range(22, 26):
		for y in range(24, 28):
			put(im, x, y, glow_d)
	put(im, 23, 25, glow)
	put(im, 24, 25, glow)

	# Right arm
	fill_rect(44, 16, 4, 4, armor_h)
	fill_rect(48, 16, 4, 4, armor_d)
	fill_rect(40, 20, 4, 12, armor)
	fill_rect(44, 20, 4, 12, plate)
	fill_rect(48, 20, 4, 12, armor)
	fill_rect(52, 20, 4, 12, armor_d)

	# Left arm (mirrored area 32-48 for slim? classic uses 40+ for right only in old;
	# modern 64x64 has left arm at 32,48)
	fill_rect(36, 48, 4, 4, armor_h)
	fill_rect(40, 48, 4, 4, armor_d)
	fill_rect(32, 52, 4, 12, armor)
	fill_rect(36, 52, 4, 12, plate)
	fill_rect(40, 52, 4, 12, armor)
	fill_rect(44, 52, 4, 12, armor_d)

	# Right leg
	fill_rect(4, 16, 4, 4, armor_h)
	fill_rect(8, 16, 4, 4, armor_d)
	fill_rect(0, 20, 4, 12, armor)
	fill_rect(4, 20, 4, 12, plate)
	fill_rect(8, 20, 4, 12, armor)
	fill_rect(12, 20, 4, 12, armor_d)

	# Left leg
	fill_rect(20, 48, 4, 4, armor_h)
	fill_rect(24, 48, 4, 4, armor_d)
	fill_rect(16, 52, 4, 12, armor)
	fill_rect(20, 52, 4, 12, plate)
	fill_rect(24, 52, 4, 12, armor)
	fill_rect(28, 52, 4, 12, armor_d)

	return im


def enceladus_ice_block() -> Image.Image:
	im = make_noise_block((170, 210, 235), amp=20, seed=7)
	# crystal veins
	for x, y in [(2, 3), (3, 4), (4, 5), (5, 6), (8, 2), (9, 3), (10, 4), (11, 8), (12, 9), (6, 11), (7, 12)]:
		put(im, x, y, (240, 250, 255, 255))
		put(im, x + 1, y, (200, 230, 250, 255))
	# rim darker
	for i in range(16):
		r, g, b, a = im.getpixel((i, 0))
		put(im, i, 0, (max(0, r - 40), max(0, g - 30), b, 255))
		r, g, b, a = im.getpixel((0, i))
		put(im, 0, i, (max(0, r - 40), max(0, g - 30), b, 255))
	return im


def methane_still() -> Image.Image:
	im = make_noise_block((210, 180, 40), amp=22, seed=3)
	for y in range(16):
		for x in range(16):
			r, g, b, a = im.getpixel((x, y))
			# occasional highlight
			if (x * 3 + y * 5) % 11 == 0:
				put(im, x, y, (min(255, r + 40), min(255, g + 30), min(255, b + 10), 255))
	return im


def methane_ice() -> Image.Image:
	im = make_noise_block((200, 190, 90), amp=16, seed=9)
	for i in range(16):
		put(im, i, i % 16, (240, 230, 160, 255))
		put(im, (i + 5) % 16, i, (180, 170, 70, 255))
	return im


def cassini_regolith() -> Image.Image:
	# dusty saturn-ring sample pile
	return powder_pile([
		(190, 175, 140), (160, 145, 115), (210, 195, 160), (120, 110, 90), (230, 210, 170),
	], seed=11)


def plume_salt() -> Image.Image:
	return powder_pile([
		(245, 250, 255), (220, 235, 245), (200, 220, 235), (255, 255, 255), (180, 200, 220),
	], seed=13)


def advancement_bg_from_block() -> Image.Image:
	"""Tileable 16x16 bg from moon_rock with cyan star flecks."""
	src = Image.open(TEX / "block/moon_rock.png").convert("RGBA").resize((16, 16), Image.NEAREST)
	im = src.copy()
	rng = random.Random(42)
	# darken slightly for UI readability
	px = im.load()
	for y in range(16):
		for x in range(16):
			r, g, b, a = px[x, y]
			px[x, y] = (max(0, int(r * 0.75)), max(0, int(g * 0.78)), min(255, int(b * 0.95 + 8)), 255)
	# sparse cyan stars / dust
	for _ in range(5):
		x, y = rng.randint(0, 15), rng.randint(0, 15)
		px[x, y] = (160, 220, 255, 255)
	return im


def main() -> None:
	# Ancient alloy from iron ingot
	iron = Image.open(VANILLA / "item_iron_ingot.png")
	save(recolor_keep_alpha(iron, iron_to_ancient), "item/ancient_alloy.png")

	# Methane bucket from water bucket
	wb = Image.open(VANILLA / "item_water_bucket.png")
	save(recolor_keep_alpha(wb, water_to_methane), "item/methane_bucket.png")

	save(fiber_bundle(), "item/martian_fiber.png")
	save(crystal_shard([(200, 255, 240), (64, 200, 180), (20, 120, 110)], 1), "item/turquoise.png")
	save(crystal_shard([(255, 245, 160), (255, 190, 40), (200, 110, 20)], 2), "item/solar_crystal.png")
	save(plume_salt(), "item/plume_salt.png")
	save(cassini_regolith(), "item/cassini_regolith.png")
	save(worker_console(), "block/worker_console.png")
	save(lunar_boss_head_item(), "item/lunar_boss_head.png")
	save(make_player_skin_lunar_boss(), "entity/lunar_boss.png")
	save(lunar_stick(), "item/lunar_stick.png")
	save(crystal_shard([(230, 240, 255), (140, 170, 230), (80, 100, 180)], 4), "item/chevron_crystal.png")
	save(energy_matrix(), "item/energy_matrix.png")
	save(miranda_note(), "item/miranda_worker_log.png")
	save(enceladus_ice_block(), "block/enceladus_ice_crystal_block.png")
	save(methane_still(), "block/methane_lake.png")
	save(methane_ice(), "block/methane_ice.png")

	OUT_BG.mkdir(parents=True, exist_ok=True)
	bg = advancement_bg_from_block()
	bg.save(OUT_BG / "galacticube.png")
	print("wrote gui/advancements/backgrounds/galacticube.png")


if __name__ == "__main__":
	main()
