"""Opaque 16x16 v3d_bevel cubes for Phobos/Deimos on the Martian sky (not potato GUI icons)."""
from pathlib import Path
import random
from PIL import Image

OUT = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\sky")
OUT.mkdir(parents=True, exist_ok=True)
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


def bevel_cube(grid, pal, *, seed=1, amp=7, cool=(0.86, 0.98, 1.08), warm=(230, 200, 170)):
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.9)), clamp(base[2] + int(n * 0.85)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.12 - 0.32 * s, cool=cool, warm=warm)
			# 1px cube bevel
			if y == 0 or x == 0:
				c = hue_shade(c, 1.18, cool=cool, warm=warm)
			if y == SIZE - 1 or x == SIZE - 1:
				c = hue_shade(c, 0.72, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


PHOBOS = [
	"aaaaaaaaaaaaaaaa",
	"aabbbbaaaaacccaa",
	"abbbbbbaaaccccba",
	"abbcbbbbaacccbba",
	"aabbdbbbaabbccaa",
	"aaabbbbbaabbbbaa",
	"aaaabbbaaaabbaaa",
	"aabbbbbbaabbbbaa",
	"abbbcbbaaabbbbba",
	"abbbbbbaaabbdbba",
	"aabbbbbaaaabbbaa",
	"aaacccaaaabbbbaa",
	"aacccccaaabbbaaa",
	"aaacccaaaabaaaaa",
	"aaaaaaaaaaaaaaaa",
	"aaaaaaaaaaaaaaaa",
]

DEIMOS = [
	"aaaaaaaaaaaaaaaa",
	"aaaabbbbaaaaaaaa",
	"aaabbbbbbaaaaaaa",
	"aabbbcbbbbaaaaaa",
	"aabbbbbbbbaaaaaa",
	"aaabbbdbbbaaaaaa",
	"aaaabbbbbaaaaaaa",
	"aaaaabbbaaaaaaaa",
	"aaaabbbbbaaaaaaa",
	"aaabbbbbbbaaaaaa",
	"aabbbbcbbbbaaaaa",
	"aaabbbbbbaaaaaaa",
	"aaaabbbbaaaaaaaa",
	"aaaaabaaaaaaaaaa",
	"aaaaaaaaaaaaaaaa",
	"aaaaaaaaaaaaaaaa",
]

PHOBOS_PAL = {
	"a": (118, 92, 72),
	"b": (148, 118, 92),
	"c": (88, 68, 54),
	"d": (175, 145, 112),
}

DEIMOS_PAL = {
	"a": (92, 88, 84),
	"b": (128, 122, 116),
	"c": (70, 68, 66),
	"d": (158, 150, 142),
}

ph = bevel_cube(PHOBOS, PHOBOS_PAL, seed=4201, amp=6, cool=(0.84, 0.98, 1.10), warm=(235, 205, 165))
de = bevel_cube(DEIMOS, DEIMOS_PAL, seed=4202, amp=5, cool=(0.90, 0.96, 1.04), warm=(210, 210, 200))
ph.save(OUT / "phobos.png")
de.save(OUT / "deimos.png")
print("wrote", OUT / "phobos.png", OUT / "deimos.png")
