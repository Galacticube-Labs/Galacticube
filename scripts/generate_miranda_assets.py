#!/usr/bin/env python3
"""Miranda Torn World textures — ice, chevron crystals, dense titanium, craft items."""
from __future__ import annotations

import os
import random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BLOCK = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/block")
ITEM = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/item")


def clamp(v: int) -> int:
	return max(0, min(255, int(v)))


def save(path: str, img: Image.Image) -> None:
	os.makedirs(os.path.dirname(path), exist_ok=True)
	img.save(path)
	print("Wrote", os.path.relpath(path, ROOT))


def load(path: str) -> Image.Image:
	img = Image.open(path).convert("RGBA")
	if img.size != (16, 16):
		img = img.resize((16, 16), Image.NEAREST)
	return img


def miranda_ice() -> Image.Image:
	rnd = random.Random(26001)
	img = Image.new("RGBA", (16, 16))
	for y in range(16):
		for x in range(16):
			band = (y // 3) % 2
			base = (150, 175, 195) if band == 0 else (120, 150, 175)
			n = rnd.randint(-18, 18)
			img.putpixel((x, y), (clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n + 8), 255))
	# chevron-ish fractures
	d = ImageDraw.Draw(img)
	for i in range(4):
		y0 = 2 + i * 3
		d.line([(1, y0), (7, y0 + 2), (14, y0)], fill=(90, 120, 150, 255))
	return img


def chevron_crystal_ore() -> Image.Image:
	base = load(os.path.join(BLOCK, "miranda_stone.png"))
	rnd = random.Random(26002)
	d = ImageDraw.Draw(base)
	c1, c2, c3 = (90, 220, 255, 255), (200, 250, 255, 255), (40, 140, 210, 255)
	for _ in range(8):
		x, y = rnd.randint(2, 13), rnd.randint(2, 13)
		# V / chevron shard
		d.point((x, y), fill=c2)
		d.point((x - 1, y + 1), fill=c1)
		d.point((x + 1, y + 1), fill=c1)
		d.point((x, y - 1), fill=c3)
		if rnd.random() < 0.5:
			d.point((x - 2, y + 2), fill=c1)
			d.point((x + 2, y + 2), fill=c1)
	return base


def miranda_dense_titanium_ore() -> Image.Image:
	base = load(os.path.join(BLOCK, "miranda_stone.png"))
	rnd = random.Random(26003)
	d = ImageDraw.Draw(base)
	# denser, brighter silver-blue pockets than normal titanium
	for _ in range(14):
		x, y = rnd.randint(1, 14), rnd.randint(1, 14)
		col = (170, 190, 220, 255) if rnd.random() < 0.6 else (210, 225, 245, 255)
		d.rectangle([x, y, x + 1, y + 1], fill=col)
	# ice overlay flecks
	for _ in range(6):
		x, y = rnd.randint(0, 15), rnd.randint(0, 15)
		d.point((x, y), fill=(180, 210, 230, 255))
	return base


def chevron_crystal_item() -> Image.Image:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	# upright crystal with chevron base
	pts = [(8, 1), (11, 7), (9, 7), (12, 14), (4, 14), (7, 7), (5, 7)]
	d.polygon(pts, fill=(70, 200, 255, 255), outline=(220, 250, 255, 255))
	d.point((8, 4), fill=(255, 255, 255, 255))
	d.point((8, 8), fill=(160, 240, 255, 255))
	return img


def energy_matrix_item() -> Image.Image:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	d.rectangle([2, 2, 13, 13], fill=(30, 40, 55, 255), outline=(90, 200, 255, 255))
	d.rectangle([5, 5, 10, 10], fill=(60, 180, 255, 255))
	d.point((7, 7), fill=(255, 255, 255, 255))
	d.point((8, 7), fill=(200, 240, 255, 255))
	for a in range(3, 13, 3):
		d.point((a, 3), fill=(120, 220, 255, 255))
		d.point((a, 12), fill=(120, 220, 255, 255))
	return img


def battery_pack_item() -> Image.Image:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	d.rectangle([3, 2, 12, 14], fill=(40, 48, 58, 255), outline=(90, 100, 120, 255))
	d.rectangle([5, 1, 10, 2], fill=(180, 190, 200, 255))
	d.rectangle([5, 5, 10, 7], fill=(60, 220, 120, 255))
	d.rectangle([5, 9, 10, 11], fill=(40, 180, 90, 255))
	return img


def miranda_worker_log_item() -> Image.Image:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	d.rectangle([3, 1, 12, 14], fill=(210, 200, 170, 255), outline=(120, 100, 70, 255))
	for y in (4, 7, 10):
		d.line([(5, y), (10, y)], fill=(90, 70, 50, 255))
	return img


def main() -> None:
	save(os.path.join(BLOCK, "miranda_ice.png"), miranda_ice())
	save(os.path.join(BLOCK, "chevron_crystal_ore.png"), chevron_crystal_ore())
	save(os.path.join(BLOCK, "miranda_dense_titanium_ore.png"), miranda_dense_titanium_ore())
	save(os.path.join(ITEM, "chevron_crystal.png"), chevron_crystal_item())
	save(os.path.join(ITEM, "energy_matrix.png"), energy_matrix_item())
	save(os.path.join(ITEM, "battery_pack.png"), battery_pack_item())
	save(os.path.join(ITEM, "miranda_worker_log.png"), miranda_worker_log_item())


if __name__ == "__main__":
	main()
