"""Earth Orbit icon — satellite (bus + solar wings), rotated 45°, padded (no crop).

Upright cross-shaped sat → rotate 45° → fit in 16×16 with transparent margin.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent
GUI = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16
# Fit box leaves transparent padding so tips are not flush with the canvas edge
INNER = 12


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


PAL = {
	"e": (170, 242, 255),
	"w": (205, 214, 226),
	"h": (150, 160, 174),
	"m": (100, 110, 124),
	"k": (58, 66, 78),
	"p": (14, 74, 114),
	"q": (30, 128, 172),
	"c": (70, 200, 228),
	"g": (58, 195, 115),
	"r": (205, 92, 58),
}

# Compact upright satellite — short wings so after 45° it stays a clear "sat cross",
# not a long diamond stick.
ROWS = [
	"......ee......",
	"......ww......",
	"......hh......",
	"......mm......",
	"pppppphhppqqqq",
	"pqcqcphhpcqcqq",
	"pcqcqpwwpcqcqc",
	"pqcqcphgpcqcqq",
	"pppppphhppqqqq",
	"......mm......",
	"......mk......",
	"......mr......",
	"......kk......",
	"..............",
]


def paint_upright() -> Image.Image:
	w, h = len(ROWS[0]), len(ROWS)
	can = 40
	img = Image.new("RGBA", (can, can), (0, 0, 0, 0))
	px = img.load()
	ox = (can - w) // 2
	oy = (can - h) // 2
	for y, row in enumerate(ROWS):
		for x, ch in enumerate(row):
			if ch == "." or ch not in PAL:
				continue
			r, g, b = PAL[ch]
			light = 1.12 - 0.26 * ((x + y) / max(1, w + h))
			if light < 1:
				t = 1 - light
				r, g, b = clamp(r * (1 - t * 0.7)), clamp(g * (1 - t * 0.9)), clamp(b * (1 - t * 0.75))
			else:
				t = light - 1
				r, g, b = (
					clamp(r + (235 - r) * t * 0.5),
					clamp(g + (225 - g) * t * 0.45),
					clamp(b + (215 - b) * t * 0.4),
				)
			px[ox + x, oy + y] = (r, g, b, 255)
	return img


def build() -> Image.Image:
	src = paint_upright()
	rot = src.rotate(45, resample=Image.Resampling.NEAREST, expand=True, fillcolor=(0, 0, 0, 0))
	bbox = rot.getbbox()
	cropped = rot.crop(bbox)
	cw, ch = cropped.size
	scale = min(INNER / cw, INNER / ch)
	nw = max(1, int(round(cw * scale)))
	nh = max(1, int(round(ch * scale)))
	scaled = cropped.resize((nw, nh), Image.Resampling.NEAREST)
	out = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
	out.paste(scaled, ((SIZE - nw) // 2, (SIZE - nh) // 2), scaled)
	return out


def main():
	img = build()
	OUT.mkdir(parents=True, exist_ok=True)
	img.save(OUT / "orbital_station.png")
	img.resize((320, 320), Image.Resampling.NEAREST).save(OUT / "_preview.png")
	img.save(GUI / "orbital_station.png")
	px = img.load()
	edge = [
		(x, y)
		for i in range(SIZE)
		for x, y in ((i, 0), (i, SIZE - 1), (0, i), (SIZE - 1, i))
		if px[x, y][3] != 0
	]
	opaque = sum(1 for y in range(SIZE) for x in range(SIZE) if px[x, y][3] > 0)
	print(f"deployed opaque={opaque} edge={edge or 'clear'}")


if __name__ == "__main__":
	main()
