"""Refined Mars v3 galactic-map 16x16 opaque CUBE drafts (fixing polar caps)."""
from pathlib import Path
import random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
GUI_DIR = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor):
	r, g, b = c
	if factor < 1.0:
		t = 1.0 - factor
		return (
			clamp(r * (1.0 - t * 0.85)),
			clamp(g * (1.0 - t * 1.10)),
			clamp(b * (1.0 - t * 0.92)),
		)
	else:
		t = factor - 1.0
		return (
			clamp(r + (245 - r) * t * 0.55),
			clamp(g + (210 - g) * t * 0.45),
			clamp(b + (165 - b) * t * 0.32),
		)


PAL = {
	"0": (98, 36, 32),    # deep canyon / dark basalt
	"1": (128, 50, 38),   # dark mare albedo
	"2": (156, 68, 46),   # rust mid-dark
	"3": (182, 88, 54),   # terracotta mid
	"4": (204, 114, 72),  # dusty ochre highland
	"5": (222, 140, 92),  # sunlit dust ridge
	"f": (214, 168, 146), # ultra-subtle dusty peach frost tint (NOT white)
}

# Pure Mars v3 surface — NO ugly white polar bars
GRID_CLEAN = [
	"3444333322333221",
	"4544433222233221",
	"4554433333333221",
	"4555443332233221",
	"4454433222233211",
	"3443332211222211",
	"3333222101122211",
	"3322211001112211",
	"3221100111222221",
	"2211111222333221",
	"2111222233443221",
	"2212233344433211",
	"3222333443322211",
	"3333333332222111",
	"2333322222221110",
	"2222221112211100",
]

# Slightly richer terrain contrast + organic dust clusters
GRID_RICH = [
	"3443322233322211",
	"4554332222333211",
	"4554433322343221",
	"4454433222344221",
	"3443322112233211",
	"3333221101222211",
	"3322211001122111",
	"3221100011122211",
	"2211001112223221",
	"2111112223333221",
	"2112222334443211",
	"2222333445432211",
	"3323334443322111",
	"3333322332211110",
	"2322221122111000",
	"2222111111100000",
]

# Ultra-subtle dusty-peach frost hint on top row only (blended, zero white blocks)
GRID_SOFT_FROST = [
	"334fff4fff433221",
	"4544444433333221",
	"4554433333333221",
	"4555443332233221",
	"4454433222233211",
	"3443332211222211",
	"3333222101122211",
	"3322211001112211",
	"3221100111222221",
	"2211111222333221",
	"2111222233443221",
	"2212233344433211",
	"3222333443322211",
	"3333333332222111",
	"2333322222221110",
	"22222f4ff2211100",
]


def render(grid, noise_amp=8, seed=9012, bevel=False):
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE
		for x, ch in enumerate(row):
			base = PAL[ch]
			n = rnd.randint(-noise_amp, noise_amp)
			c = (clamp(base[0] + n), clamp(base[1] + n * 0.85), clamp(base[2] + n * 0.78))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.15 - 0.36 * s)
			if bevel:
				if x == 0 or y == 0:
					c = hue_shade(c, 1.15)
				elif x == SIZE - 1 or y == SIZE - 1:
					c = hue_shade(c, 0.78)
			px[x, y] = (*c, 255)
	return img


def main():
	drafts = {
		"mars_v3a_clean": render(GRID_CLEAN, noise_amp=9, seed=9012, bevel=False),
		"mars_v3b_rich_grain": render(GRID_RICH, noise_amp=13, seed=4411, bevel=False),
		"mars_v3c_soft_frost": render(GRID_SOFT_FROST, noise_amp=9, seed=9012, bevel=False),
		"mars_v3d_bevel": render(GRID_CLEAN, noise_amp=10, seed=9012, bevel=True),
	}

	for old in OUT.glob("mars_v*.png"):
		if old.stem not in drafts:
			old.unlink()

	for name, im in drafts.items():
		assert im.size == (16, 16)
		for y in range(16):
			for x in range(16):
				assert im.getpixel((x, y))[3] == 255
		im.save(OUT / f"{name}.png")

	tile = 128
	gap = 14
	items = [("CURRENT (32px)", Image.open(GUI_DIR / "planet_mars.png").convert("RGBA"))] + list(drafts.items())
	w = len(items) * (tile + gap) + gap
	h = gap + tile + 22 + 12 + 100 + gap
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)

	srnd = random.Random(101)
	for _ in range(90):
		sx, sy = srnd.randint(0, w - 1), srnd.randint(0, h - 1)
		v = srnd.randint(55, 130)
		sheet.putpixel((sx, sy), (v, v, min(255, v + 20)))

	for i, (label, im) in enumerate(items):
		x = gap + i * (tile + gap)
		y = gap
		up = im.resize((tile, tile), Image.NEAREST)
		sheet.paste(up, (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(48, 56, 78))
		dr.text((x, y + tile + 4), label, fill=(235, 238, 245))

	y2 = gap + tile + 34
	dr.text((gap, y2), "In-map scale (30px) next to existing Sol planets:", fill=(180, 192, 215))
	y_strip = y2 + 20
	neighbors = [
		GUI_DIR / "planet_mercury.png",
		GUI_DIR / "planet_venus.png",
		GUI_DIR / "planet_earth.png",
	]
	jup = Image.open(GUI_DIR / "planet_jupiter.png").convert("RGBA")

	for idx, (label, im) in enumerate(drafts.items()):
		bx = gap + idx * 178
		by = y_strip
		dr.line([(bx, by + 16), (bx + 162, by + 16)], fill=(34, 42, 64))
		cx = bx + 4
		for n_path in neighbors:
			nim = Image.open(n_path).convert("RGBA").resize((22, 22), Image.NEAREST)
			sheet.paste(nim, (cx, by + 5))
			cx += 28
		mim = im.resize((30, 30), Image.NEAREST)
		sheet.paste(mim, (cx, by + 1))
		dr.rectangle([cx - 1, by, cx + 30, by + 31], outline=(235, 130, 88))
		cx += 38
		jim = jup.resize((32, 32), Image.NEAREST)
		sheet.paste(jim, (cx, by))
		dr.text((bx, by + 40), label.replace("mars_", ""), fill=(215, 220, 232))

	sheet.save(OUT / "_preview.png")
	print("wrote", len(drafts), "v3 variants to", OUT)


if __name__ == "__main__":
	main()
