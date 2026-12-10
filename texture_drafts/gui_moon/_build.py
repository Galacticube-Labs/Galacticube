"""Earth's Moon galactic-map icon — soft maria, no charcoal blotches.

v3d_bevel cube: soft grain, diagonal light, hue-shifted ash (cool slate shadows /
warm silver lights). Maria are mid-tone dust basins, not dark gray stamps.
"""
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
GUI = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def shade(c, f):
	r, g, b = c
	if f < 1.0:
		t = 1.0 - f
		# cooler shadows (slate-blue)
		return (
			clamp(r * (1.0 - t * 0.72)),
			clamp(g * (1.0 - t * 0.68)),
			clamp(b * (1.0 - t * 0.55) + 8 * t),
		)
	t = f - 1.0
	# warmer lights (silver-ash / faint peach)
	return (
		clamp(r + (245 - r) * t * 0.55),
		clamp(g + (236 - g) * t * 0.48),
		clamp(b + (220 - b) * t * 0.35),
	)


# Soft lunar palette — no charcoal blobs
PAL = {
	"0": (118, 122, 132),  # soft basin (was ~80 charcoal)
	"1": (138, 142, 150),  # light mare
	"2": (158, 160, 166),  # highland mid
	"3": (176, 178, 182),  # bright regolith
	"4": (194, 196, 198),  # sunlit ridge
	"5": (212, 210, 204),  # warm highlight ash
}

# Soft maria as mid-tones (0/1), not solid dark stamps; crater rims as 4 rings
GRID = [
	"5444333222333444",
	"5544332111233445",
	"5443321111123344",
	"4433211011122334",
	"4332110111222334",
	"3322110122233343",
	"3221101223344433",
	"2211122334444332",
	"2212233445544322",
	"1222334455433221",
	"1122344554432211",
	"1223344554332111",
	"2233445443322112",
	"2334454333222112",
	"3344433222211122",
	"3333322221111222",
]


def render(grid):
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	# fixed soft grain (no RNG blotches)
	grain = [
		[0, 2, -1, 1, 0, -2, 1, 0, 2, -1, 0, 1, -2, 0, 1, -1],
		[1, -1, 0, 2, -2, 0, 1, -1, 0, 2, -1, 0, 1, -2, 0, 1],
		[-1, 0, 2, -1, 1, 0, -2, 1, 0, -1, 2, 0, -1, 1, 0, -2],
		[0, 1, -2, 0, 2, -1, 0, 1, -1, 0, 1, -2, 0, 2, -1, 0],
		[2, -1, 0, 1, -1, 2, 0, -2, 1, 0, -1, 1, 0, -1, 2, 0],
		[-2, 0, 1, -1, 0, 1, 2, 0, -1, 1, 0, -2, 1, 0, -1, 1],
		[1, 0, -1, 2, 0, -2, 1, -1, 0, 2, -1, 0, 1, -1, 0, 2],
		[0, -2, 1, 0, 1, -1, 0, 2, -2, 0, 1, -1, 0, 1, -2, 0],
		[-1, 1, 0, -1, 2, 0, -1, 1, 0, -1, 2, 0, -2, 1, 0, -1],
		[1, 0, 2, -1, 0, 1, -2, 0, 1, -1, 0, 2, -1, 0, 1, 0],
		[0, -1, 1, 0, -2, 1, 0, -1, 2, 0, -1, 1, 0, -2, 1, 0],
		[2, 0, -1, 1, 0, -1, 1, 0, -2, 1, 0, -1, 2, 0, -1, 1],
		[-1, 2, 0, -2, 1, 0, -1, 2, 0, -1, 1, 0, -1, 1, 0, -2],
		[0, 1, -1, 0, 1, -2, 0, 1, -1, 0, 2, -1, 0, 1, -1, 0],
		[1, -2, 0, 1, -1, 0, 2, -1, 0, 1, -2, 0, 1, -1, 0, 1],
		[-1, 0, 1, -1, 0, 1, -1, 0, 1, -1, 0, 1, -1, 0, 1, -1],
	]
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			base = PAL[ch]
			n = grain[y][x]
			c = (clamp(base[0] + n), clamp(base[1] + n * 0.9), clamp(base[2] + n * 0.75))
			# diagonal top-left light
			c = shade(c, 1.14 - 0.34 * ((x + y) / 30.0))
			# 1px cube bevel
			if x == 0 or y == 0:
				c = shade(c, 1.18)
			elif x == SIZE - 1 or y == SIZE - 1:
				c = shade(c, 0.76)
			px[x, y] = (*c, 255)
	# soft crater rims (mid rings, not filled dark)
	for cx, cy, r in ((4, 3, 2), (10, 10, 2), (7, 7, 1)):
		for y in range(SIZE):
			for x in range(SIZE):
				d2 = (x - cx) ** 2 + (y - cy) ** 2
				if d2 == r * r or d2 == r * r - 1:
					r0, g0, b0, _ = px[x, y]
					px[x, y] = (clamp(r0 - 18), clamp(g0 - 14), clamp(b0 - 8), 255)
	return img


def main():
	im = render(GRID)
	im.save(OUT / "moon_v3d_bevel.png")
	im.save(OUT / "planet_moon.png")

	# preview
	tile = 128
	gap = 16
	cur = Image.open(GUI / "planet_moon.png").convert("RGBA")
	w = gap * 3 + tile * 2
	h = gap * 3 + tile + 28 + 48
	sheet = Image.new("RGB", (w, h), (12, 14, 22))
	dr = ImageDraw.Draw(sheet)
	for i, (label, img) in enumerate([("CURRENT", cur), ("SOFT maria", im)]):
		x = gap + i * (tile + gap)
		y = gap
		sheet.paste(img.resize((tile, tile), Image.NEAREST), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(70, 80, 110))
		dr.text((x, y + tile + 4), label, fill=(230, 234, 245))
	y2 = gap + tile + 28
	dr.text((gap, y2), "In-map ~30px", fill=(170, 180, 205))
	cx = gap
	for n in ("planet_mercury.png", "planet_earth.png"):
		nim = Image.open(GUI / n).convert("RGBA").resize((28, 28), Image.NEAREST)
		sheet.paste(nim, (cx, y2 + 16))
		cx += 34
	mim = im.resize((30, 30), Image.NEAREST)
	sheet.paste(mim, (cx, y2 + 15))
	dr.rectangle([cx - 1, y2 + 14, cx + 30, y2 + 45], outline=(235, 140, 90))
	sheet.save(OUT / "_preview.png")
	print("wrote soft moon draft + _preview.png")


if __name__ == "__main__":
	main()
