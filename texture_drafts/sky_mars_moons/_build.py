"""Draft Phobos & Deimos for Martian sky — opaque 16x16 v3d_bevel cubes.

NOT the irregular GUI potato icons. Sky billboards need full opaque squares.
Deploy to assets/galacticube/textures/sky/ only after user approval.
"""
from __future__ import annotations

from pathlib import Path
import random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.85, 1.10, 0.92), warm=(245, 210, 165)):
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
		clamp(r + (warm[0] - r) * t * 0.55),
		clamp(g + (warm[1] - g) * t * 0.45),
		clamp(b + (warm[2] - b) * t * 0.32),
	)


def render(grid, pal, *, seed=1, amp=8, cool=(0.85, 1.10, 0.92), warm=(245, 210, 165)):
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE, f"row {y}: {len(row)}"
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.85)), clamp(base[2] + int(n * 0.78)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.15 - 0.36 * s, cool=cool, warm=warm)
			# 1px cube bevel
			if x == 0 or y == 0:
				c = hue_shade(c, 1.15, cool=cool, warm=warm)
			elif x == SIZE - 1 or y == SIZE - 1:
				c = hue_shade(c, 0.78, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


def preview(img: Image.Image, label: str) -> Image.Image:
	scale = 20
	big = img.resize((SIZE * scale, SIZE * scale), Image.NEAREST)
	canvas = Image.new("RGBA", (big.width + 24, big.height + 48), (12, 14, 22, 255))
	canvas.paste(big, (12, 28))
	draw = ImageDraw.Draw(canvas)
	draw.text((12, 8), label, fill=(200, 210, 230, 255))
	# dark map strip
	strip = Image.new("RGBA", (big.width + 24, 28), (8, 10, 16, 255))
	tile = img.resize((16, 16), Image.NEAREST)
	for x in range(0, strip.width, 20):
		strip.paste(tile, (x + 4, 6))
	out = Image.new("RGBA", (canvas.width, canvas.height + strip.height), (12, 14, 22, 255))
	out.paste(canvas, (0, 0))
	out.paste(strip, (0, canvas.height))
	return out


BODIES = {
	"phobos": {
		"seed": 4201,
		"amp": 4,
		"cool": (0.84, 0.98, 1.10),
		"warm": (235, 205, 165),
		"pal": {
			"0": (102, 78, 62),
			"1": (122, 96, 76),
			"2": (140, 112, 88),
			"3": (156, 126, 98),
			"4": (170, 138, 108),
			"c": (88, 68, 54),  # soft crater (not black hole)
		},
		# Soft Stickney — no hot rim pixels
		"grid": [
			"2333222233332211",
			"33443322cc332211",
			"3444433cccc33221",
			"3444433ccc333221",
			"3334433223332211",
			"2333344333322211",
			"2233334433332211",
			"2223333443322111",
			"1222333444332211",
			"1122233344432211",
			"1112223334433211",
			"1111222333443211",
			"0111122233343210",
			"0011112223332100",
			"0001111222321000",
			"0000111122211000",
		],
	},
	"deimos": {
		"seed": 4202,
		"amp": 5,
		"cool": (0.90, 0.96, 1.04),
		"warm": (200, 198, 190),
		"pal": {
			"0": (78, 76, 74),
			"1": (96, 92, 88),
			"2": (114, 110, 104),
			"3": (132, 126, 120),
			"4": (148, 142, 134),
			"c": (70, 68, 66),  # soft crater
		},
		# Even gray face — subtle pits only
		"grid": [
			"2333222233322211",
			"3344332233432211",
			"3444433334443221",
			"3444c43334443221",
			"3444443334443221",
			"3344433334432211",
			"2334332233322111",
			"2233222101222111",
			"2222211001122211",
			"1222110111223221",
			"112111122233c221",
			"1111222233443211",
			"2112233344432211",
			"2223333443322110",
			"1222222332211100",
			"1112221122110000",
		],
	},
}


def main():
	tiles = []
	for name, body in BODIES.items():
		img = render(
			body["grid"],
			body["pal"],
			seed=body["seed"],
			amp=body["amp"],
			cool=body["cool"],
			warm=body["warm"],
		)
		img.save(OUT / f"{name}.png")
		prev = preview(img, f"{name}  v3d_bevel  (sky draft)")
		prev.save(OUT / f"_{name}_preview.png")
		tiles.append((name, img))
		print("draft", name, img.size)

	# Family strip
	pad = 8
	cell = 16 * 12
	fam = Image.new("RGBA", (pad * 3 + cell * 2, pad * 2 + cell + 24), (10, 12, 18, 255))
	draw = ImageDraw.Draw(fam)
	draw.text((pad, 4), "Phobos | Deimos  —  sky v3d_bevel drafts (awaiting approval)", fill=(180, 190, 210, 255))
	for i, (name, img) in enumerate(tiles):
		big = img.resize((cell, cell), Image.NEAREST)
		fam.paste(big, (pad + i * (cell + pad), pad + 20))
	fam.save(OUT / "_family_preview.png")
	print("wrote", OUT / "_family_preview.png")


if __name__ == "__main__":
	main()
