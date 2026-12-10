"""Phobos & Deimos galactic-map icons — opaque 16×16 v3d_bevel cubes (same house style as Mars)."""
from __future__ import annotations

from pathlib import Path
import random
import shutil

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


def render(grid, pal, *, seed=1, amp=8, cool=(0.86, 0.98, 1.08), warm=(230, 200, 170)):
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE, f"row {y}: {len(row)}"
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.88)), clamp(base[2] + int(n * 0.82)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.15 - 0.36 * s, cool=cool, warm=warm)
			# 1px cube bevel
			if x == 0 or y == 0:
				c = hue_shade(c, 1.15, cool=cool, warm=warm)
			elif x == SIZE - 1 or y == SIZE - 1:
				c = hue_shade(c, 0.78, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


BODIES = {
	# Phobos — warm dusty brown; big Stickney crater (upper-left dark bowl + rim)
	"phobos": {
		"seed": 5211,
		"amp": 7,
		"cool": (0.82, 0.98, 1.12),
		"warm": (240, 198, 150),
		"pal": {
			"0": (52, 40, 34),
			"1": (78, 60, 48),
			"2": (104, 82, 64),
			"3": (130, 102, 78),
			"4": (156, 124, 94),
			"5": (180, 144, 108),
			"c": (32, 24, 22),
			"r": (168, 132, 98),
		},
		"grid": [
			"3444333223344321",
			"4554432cc2344432",
			"454432cccc334543",
			"34421ccccc234543",
			"33211ccc11234543",
			"2211233322123443",
			"1122344r54321122",
			"2233455443321122",
			"3344554433222123",
			"3444333221223343",
			"2332211221233443",
			"2221122212334432",
			"2211223322344321",
			"3222334322344321",
			"4333443223343210",
			"3344332233432100",
		],
	},
	# Deimos — cooler gray-beige; smaller scattered pits, different plate layout
	"deimos": {
		"seed": 5212,
		"amp": 6,
		"cool": (0.90, 0.96, 1.04),
		"warm": (220, 214, 198),
		"pal": {
			"0": (56, 54, 60),
			"1": (78, 76, 82),
			"2": (100, 98, 102),
			"3": (122, 118, 120),
			"4": (144, 138, 134),
			"5": (166, 158, 148),
			"c": (40, 38, 44),
		},
		"grid": [
			"2334433223344322",
			"3443322112344333",
			"4332211222334443",
			"3322112c12233432",
			"3221122211233432",
			"2211233322122332",
			"1122344433211222",
			"223344554432c122",
			"3344554433222122",
			"3444333221223343",
			"2332211221233443",
			"22211c2212333432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
}


def preview(results: dict[str, Image.Image]):
	tile, gap = 128, 16
	w = gap * 4 + tile * 3
	h = gap * 3 + tile + 40
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 8), "Phobos / Deimos cubes (v3d_bevel) vs Mars", fill=(210, 220, 235))

	mars = GUI / "planet_mars.png"
	items = []
	if mars.exists():
		items.append(("mars", Image.open(mars).convert("RGBA")))
	items.append(("phobos", results["phobos"]))
	items.append(("deimos", results["deimos"]))

	for i, (label, im) in enumerate(items):
		x = gap + i * (tile + gap)
		y = 28 + gap
		up = im.resize((tile, tile), Image.NEAREST)
		sheet.paste(up.convert("RGB"), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(48, 56, 78))
		dr.text((x, y + tile + 4), label, fill=(230, 235, 245))

	sheet.save(OUT / "_preview.png")


def main(*, deploy: bool = False):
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
		for y in range(SIZE):
			for x in range(SIZE):
				assert img.getpixel((x, y))[3] == 255
		img.save(OUT / f"{key}.png")
		results[key] = img
		print("wrote draft", key)
	preview(results)
	print("preview ->", OUT / "_preview.png")

	if deploy:
		GUI.mkdir(parents=True, exist_ok=True)
		for key, img in results.items():
			dest = GUI / f"{key}.png"
			img.save(dest)
			print("deployed", dest)


if __name__ == "__main__":
	main(deploy=True)
