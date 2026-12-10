#!/usr/bin/env python3
"""
Mercury Update textures — same pipeline as global ores / planet ice / enceladus crystal.
Does NOT invent a new art style.
"""
from __future__ import annotations
import os, random, sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
BLOCK = ROOT / "src/main/resources/assets/galacticube/textures/block"
ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"

def clamp(v: int) -> int:
	return max(0, min(255, int(v)))

def save(path: Path, img: Image.Image) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	tmp = path.with_name(path.name + ".tmp.png")
	img.save(str(tmp), format="PNG")
	os.replace(str(tmp), str(path))
	print("Wrote", path.relative_to(ROOT))

# ── same as scripts/generate_global_ore_textures.py ──

def noisy_stone(seed: int, base=(100, 90, 85)) -> Image.Image:
	rnd = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y in range(16):
		for x in range(16):
			n = rnd.randint(-18, 18)
			r, g, b = base
			px[x, y] = (clamp(r + n), clamp(g + n), clamp(b + n), 255)
			if rnd.random() < 0.06:
				px[x, y] = (clamp(r + n - 22), clamp(g + n - 22), clamp(b + n - 22), 255)
	return img

def add_ore_specks(img: Image.Image, seed: int, color: tuple[int, int, int], count: int = 38) -> Image.Image:
	rnd = random.Random(seed)
	px = img.load()
	for _ in range(count):
		x = rnd.randint(0, 15)
		y = rnd.randint(0, 15)
		for dx, dy in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]:
			if rnd.random() < 0.55:
				xx, yy = x + dx, y + dy
				if 0 <= xx < 16 and 0 <= yy < 16:
					r, g, b, a = px[xx, yy]
					cr, cg, cb = color
					px[xx, yy] = (
						clamp((r * 0.4) + (cr * 0.6)),
						clamp((g * 0.4) + (cg * 0.6)),
						clamp((b * 0.4) + (cb * 0.6)),
						255,
					)
	return img

def ingot(seed: int, base: tuple[int, int, int], shine: tuple[int, int, int]) -> Image.Image:
	"""Same shape as titanium/nickel/uranium ingots."""
	rnd = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y in range(4, 12):
		for x in range(3, 13):
			t = (x - 3) / 10
			r = clamp(base[0] * (0.75 + 0.35 * (1 - t)))
			g = clamp(base[1] * (0.75 + 0.35 * (1 - t)))
			b = clamp(base[2] * (0.75 + 0.35 * (1 - t)))
			px[x, y] = (r, g, b, 255)
	for y in range(5, 7):
		for x in range(4, 12):
			if rnd.random() < 0.85:
				px[x, y] = (shine[0], shine[1], shine[2], 255)
	return img

def crystal_shard(seed: int, outline, fill1, fill2, sparkle) -> Image.Image:
	"""Same shard layout as enceladus_ice_crystal."""
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	rnd = random.Random(seed)
	poly = [(8, 1), (12, 5), (10, 14), (6, 15), (4, 7)]
	d.polygon(poly, fill=fill1)
	d.line(poly + [poly[0]], fill=outline, width=1)
	d.polygon([(8, 3), (10, 6), (9, 12), (6, 11), (6, 7)], fill=fill2)
	for _ in range(12):
		x, y = rnd.randint(0, 15), rnd.randint(0, 15)
		if img.getpixel((x, y))[3] == 0 and rnd.random() < 0.25:
			img.putpixel((x, y), sparkle)
	return img

def mercury_ice(seed: int = 55) -> Image.Image:
	"""Same idea as generate_planet_block_textures_v2.generate_ice (no fbm — soft noise + cracks)."""
	rnd = random.Random(seed)
	base = (175, 200, 220)
	secondary = (210, 230, 245)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y in range(16):
		for x in range(16):
			t = 0.45 + 0.1 * (((x * 3 + y * 5) % 7) / 7.0)
			n = rnd.randint(-10, 10)
			r = clamp(base[0] * (1 - t) + secondary[0] * t + n)
			g = clamp(base[1] * (1 - t) + secondary[1] * t + n)
			b = clamp(base[2] * (1 - t) + secondary[2] * t + n)
			px[x, y] = (r, g, b, 255)
	# cracks like other ices
	for _ in range(2):
		x, y = rnd.randint(1, 14), rnd.randint(1, 14)
		for step in range(8):
			px[x, y] = (230, 245, 255, 255)
			x = max(0, min(15, x + rnd.choice([-1, 0, 1])))
			y = max(0, min(15, y + rnd.choice([-1, 0, 1])))
	return img

def restore_mercury_surface() -> None:
	"""Re-run original mercury stone/dust generator (do not keep the bad noisy rewrite)."""
	sys.path.insert(0, str(ROOT))
	import generate_mercury_textures as gmt
	stone = gmt.create_mercury_stone()
	dust = gmt.create_mercury_dust()
	save(BLOCK / "mercury_stone.png", stone)
	save(BLOCK / "mercury_dust.png", dust)

def main() -> None:
	restore_mercury_surface()

	# Ores: mercury-stone base + speck veins (like titanium_ore on stone)
	mercury_base = (100, 90, 85)
	turquoise = add_ore_specks(noisy_stone(110, mercury_base), 1110, (45, 165, 155), count=36)
	solar = add_ore_specks(noisy_stone(120, mercury_base), 1220, (220, 175, 55), count=32)
	save(BLOCK / "turquoise_ore.png", turquoise)
	save(BLOCK / "solar_crystal_ore.png", solar)
	save(BLOCK / "mercury_ice.png", mercury_ice())

	# Items: crystal shard / ingot vocabulary already in the mod
	save(ITEM / "turquoise.png", crystal_shard(
		201,
		outline=(15, 90, 95, 255),
		fill1=(40, 160, 150, 255),
		fill2=(120, 220, 210, 255),
		sparkle=(190, 255, 250, 180),
	))
	save(ITEM / "solar_crystal.png", crystal_shard(
		202,
		outline=(140, 90, 20, 255),
		fill1=(230, 170, 40, 255),
		fill2=(255, 230, 140, 255),
		sparkle=(255, 250, 200, 180),
	))
	save(ITEM / "ancient_alloy.png", ingot(203, (165, 130, 75), (230, 200, 140)))
	print("Mercury update textures matched to existing style.")

if __name__ == "__main__":
	main()
