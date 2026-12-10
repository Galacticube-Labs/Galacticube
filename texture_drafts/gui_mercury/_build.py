"""Mercury galactic-map icon — soft craters, no charcoal blotches. Opaque v3d_bevel cube."""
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
		# cooler slate shadow
		return (
			clamp(r * (1.0 - t * 0.70)),
			clamp(g * (1.0 - t * 0.72)),
			clamp(b * (1.0 - t * 0.58) + 10 * t),
		)
	t = f - 1.0
	# warmer ash / faint ochre light
	return (
		clamp(r + (245 - r) * t * 0.50),
		clamp(g + (228 - g) * t * 0.42),
		clamp(b + (200 - b) * t * 0.28),
	)


# Soft Mercury — dusty taupe, mid basins (not near-black)
PAL = {
	"0": (128, 118, 108),  # soft basin
	"1": (148, 136, 122),  # mid-dark regolith
	"2": (168, 154, 136),  # highland
	"3": (186, 170, 148),  # bright crust
	"4": (204, 188, 162),  # sunlit ridge
	"5": (222, 206, 178),  # warm highlight
}

GRID = [
	"5444333222333444",
	"5544322111233445",
	"5443211111123344",
	"4432110111222334",
	"4321101122233343",
	"3211112233344432",
	"2211223344554332",
	"2112334455544322",
	"1223344555433211",
	"1223445544332211",
	"1123345443322111",
	"1223344333221112",
	"2233443322211122",
	"2334433222111222",
	"3344332221111223",
	"3333322211112222",
]

GRAIN = [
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


def render(grid):
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			base = PAL[ch]
			n = GRAIN[y][x]
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.9)), clamp(base[2] + int(n * 0.7)))
			c = shade(c, 1.14 - 0.34 * ((x + y) / 30.0))
			if x == 0 or y == 0:
				c = shade(c, 1.18)
			elif x == SIZE - 1 or y == SIZE - 1:
				c = shade(c, 0.76)
			px[x, y] = (*c, 255)
	# soft crater rims only
	for cx, cy, r in ((5, 4, 2), (11, 11, 2), (8, 7, 1)):
		for y in range(SIZE):
			for x in range(SIZE):
				d2 = (x - cx) ** 2 + (y - cy) ** 2
				if d2 == r * r or d2 == r * r - 1:
					r0, g0, b0, _ = px[x, y]
					px[x, y] = (clamp(r0 - 16), clamp(g0 - 14), clamp(b0 - 10), 255)
	return img


def main():
	im = render(GRID)
	im.save(OUT / "mercury_v3d_bevel.png")
	im.save(OUT / "planet_mercury.png")
	im.save(GUI / "planet_mercury.png")

	tile, gap = 128, 16
	cur = Image.open(GUI / "planet_mercury.png").convert("RGBA")  # already overwritten — keep draft compare via soft only
	# re-read old from backup? already overwritten by save above of soft to GUI.
	# For preview: show soft only vs a regenerated "harsh" isn't needed — show soft + neighbors
	w = gap * 3 + tile * 2
	h = gap * 3 + tile + 76
	sheet = Image.new("RGB", (w, h), (12, 14, 22))
	dr = ImageDraw.Draw(sheet)
	# show moon soft + mercury soft for family feel
	moon = Image.open(GUI / "planet_moon.png").convert("RGBA")
	for i, (label, img) in enumerate([("Moon soft", moon), ("Mercury soft", im)]):
		x = gap + i * (tile + gap)
		sheet.paste(img.resize((tile, tile), Image.NEAREST), (x, gap))
		dr.rectangle([x - 1, gap - 1, x + tile, gap + tile], outline=(70, 80, 110))
		dr.text((x, gap + tile + 4), label, fill=(230, 234, 245))
	sheet.save(OUT / "_preview.png")
	print("wrote soft mercury + deployed")


if __name__ == "__main__":
	main()
