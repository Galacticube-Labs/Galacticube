"""Phobos & Deimos galactic-map icons — ONLY irregular (non-cube) silhouettes.

Exception to the cube rule: potato-shaped moons. Transparent corners carve an
uneven outline (NOT a smooth circle). Hand grid + soft grain + diagonal light.
"""
from __future__ import annotations

from pathlib import Path
import random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
GUI = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.86, 0.98, 1.08), warm=(230, 200, 170)):
	r, g, b = c
	if factor < 1.0:
		t = 1.0 - factor
		return (
			clamp(r * (1.0 - t * cool[0])),
			clamp(g * (1.0 - t * cool[1])),
			clamp(b * (1.0 - t * cool[2])),
		)
	t = factor - 1.0
	return (
		clamp(r + (warm[0] - r) * t * 0.50),
		clamp(g + (warm[1] - g) * t * 0.45),
		clamp(b + (warm[2] - b) * t * 0.36),
	)


def render(mask_grid, pal, *, seed=1, amp=5, cool=(0.86, 0.98, 1.08), warm=(230, 200, 170)):
	"""mask_grid: '.' = transparent, other chars = palette keys."""
	assert len(mask_grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
	px = img.load()
	solid = {(x, y) for y, row in enumerate(mask_grid) for x, ch in enumerate(row) if ch != "."}
	for y, row in enumerate(mask_grid):
		assert len(row) == SIZE
		for x, ch in enumerate(row):
			if ch == ".":
				continue
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.88)), clamp(base[2] + int(n * 0.82)))
			# diagonal top-left light
			s = (x + y) / 30.0
			c = hue_shade(c, 1.16 - 0.38 * s, cool=cool, warm=warm)
			# potato rim: lit on TL, shaded on BR
			edge = any((x + dx, y + dy) not in solid for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)))
			if edge:
				if x + y < 15:
					c = hue_shade(c, 1.14, cool=cool, warm=warm)
				else:
					c = hue_shade(c, 0.78, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


BODIES = {
	# Phobos — long potato, big Stickney bite scooped from the LEFT (dark floor + rim)
	"phobos": {
		"seed": 4211,
		"amp": 5,
		"cool": (0.82, 0.98, 1.12),
		"warm": (240, 198, 150),
		"pal": {
			"0": (48, 36, 30),
			"1": (72, 54, 44),
			"2": (98, 76, 58),
			"3": (124, 96, 72),
			"4": (152, 118, 88),
			"5": (178, 140, 104),
			"6": (198, 158, 118),
			"c": (28, 22, 20),  # Stickney deep floor
			"r": (160, 122, 90),  # crater rim highlight
		},
		"grid": [
			"........3443....",
			"......3445543...",
			"....3344c65543..",
			"...3443cccc5433.",
			"..33421ccccr543.",
			".2332111cc234543",
			".233221122345543",
			"223344r543345432",
			"2344554432345432",
			".34443332234543.",
			".23332211234532.",
			"..2211cc123432..",
			"...2112223432...",
			"....23332132....",
			".....344322.....",
			"......2332......",
		],
	},
	# Deimos — smaller, chunkier lump; cooler gray-beige; bumpy RIGHT, flat-ish left
	"deimos": {
		"seed": 4212,
		"amp": 4,
		"cool": (0.90, 0.96, 1.04),
		"warm": (220, 214, 198),
		"pal": {
			"0": (58, 56, 62),
			"1": (78, 76, 82),
			"2": (100, 98, 102),
			"3": (122, 118, 120),
			"4": (144, 138, 134),
			"5": (164, 156, 148),
			"6": (182, 172, 160),
			"c": (42, 40, 46),
		},
		"grid": [
			"........233.....",
			"......234543....",
			".....34432543...",
			"....3442112543..",
			"...233211c12543.",
			"..223321cc12354.",
			"..23344322124543",
			".234455443223543",
			"..3444332212543.",
			"..233221123543..",
			"...2211223432...",
			"....22321243....",
			".....344323.....",
			"......34421.....",
			".......232......",
			"........22......",
		],
	},
}


def preview(results: dict[str, Image.Image]):
	tile, gap = 128, 16
	w = gap * 4 + tile * 3
	h = gap * 3 + tile + 40
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 8), "Phobos / Deimos irregular (draft) vs Mars cube", fill=(210, 220, 235))

	mars = GUI / "planet_mars.png"
	items = []
	if mars.exists():
		items.append(("mars cube", Image.open(mars).convert("RGBA")))
	items.append(("phobos", results["phobos"]))
	items.append(("deimos", results["deimos"]))

	for i, (label, im) in enumerate(items):
		x = gap + i * (tile + gap)
		y = 28 + gap
		chk = Image.new("RGBA", (tile, tile), (28, 28, 34, 255))
		cd = ImageDraw.Draw(chk)
		for cy in range(0, tile, 8):
			for cx in range(0, tile, 8):
				if ((cx // 8) + (cy // 8)) % 2 == 0:
					cd.rectangle([cx, cy, cx + 7, cy + 7], fill=(40, 40, 48, 255))
		up = im.resize((tile, tile), Image.NEAREST)
		chk.paste(up, (0, 0), up)
		sheet.paste(chk.convert("RGB"), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(48, 56, 78))
		dr.text((x, y + tile + 4), label, fill=(230, 235, 245))

	sheet.save(OUT / "_preview.png")


def main():
	OUT.mkdir(parents=True, exist_ok=True)
	results = {}
	for key, cfg in BODIES.items():
		img = render(
			cfg["grid"],
			cfg["pal"],
			seed=cfg["seed"],
			amp=cfg["amp"],
			cool=cfg["cool"],
			warm=cfg["warm"],
		)
		alphas = {img.getpixel((x, y))[3] for y in range(16) for x in range(16)}
		assert 0 in alphas and 255 in alphas, key
		img.save(OUT / f"{key}.png")
		results[key] = img
		print("wrote", key)
	preview(results)
	print("preview ->", OUT / "_preview.png")


if __name__ == "__main__":
	main()
